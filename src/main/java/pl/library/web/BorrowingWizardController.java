package pl.library.web;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.library.domain.LoanRuleException;
import pl.library.service.AccountService;
import pl.library.service.CopyLockManager;
import pl.library.service.CopyService;
import pl.library.service.LoanService;
import pl.library.web.BorrowingFlow.Step;

/**
 * Borrowing wizard: choose reader, choose copy, confirm.
 * The state lives in the session (Server Session State),
 * the order of steps in BorrowingFlow (Application Controller).
 */
@Controller
@SessionAttributes("wizard")
public class BorrowingWizardController {

    private static final String COPY_RESERVED = "Someone else is borrowing this copy now. Choose another one.";

    private final BorrowingFlow flow;
    private final AccountService accountService;
    private final CopyService copyService;
    private final LoanService loanService;
    private final CopyLockManager copyLocks;

    public BorrowingWizardController(BorrowingFlow flow, AccountService accountService,
                                     CopyService copyService, LoanService loanService,
                                     CopyLockManager copyLocks) {
        this.flow = flow;
        this.accountService = accountService;
        this.copyService = copyService;
        this.loanService = loanService;
        this.copyLocks = copyLocks;
    }

    /** Called only when the session has no wizard yet. */
    @ModelAttribute("wizard")
    public BorrowingWizardState newWizard() {
        return new BorrowingWizardState();
    }

    /** Starts from the beginning. With copyId (link on the book page) the copy step is skipped. */
    @GetMapping("/borrow")
    public String start(@RequestParam(required = false) Long copyId,
                        @ModelAttribute(name = "wizard", binding = false) BorrowingWizardState wizard,
                        RedirectAttributes redirect) {
        releaseCopy(wizard);
        wizard.reset();
        if (copyId != null && !reserveCopy(wizard, copyId)) {
            redirect.addFlashAttribute("error", COPY_RESERVED);
        }
        return flow.nextStep(wizard).redirect();
    }

    @GetMapping("/borrow/reader")
    public String readerStep(Model model) {
        model.addAttribute("readers", accountService.listReaders());
        return Step.READER.view();
    }

    @PostMapping("/borrow/reader")
    public String chooseReader(@RequestParam Long readerId,
                               @ModelAttribute(name = "wizard", binding = false) BorrowingWizardState wizard,
                               RedirectAttributes redirect) {
        if (!accountService.getAccount(readerId).canBorrow()) {
            redirect.addFlashAttribute("error", "This reader cannot borrow now: loan limit reached or overdue loans");
            return Step.READER.redirect();
        }
        wizard.chooseReader(readerId);
        return flow.nextStep(wizard).redirect();
    }

    @GetMapping("/borrow/copy")
    public String copyStep(@ModelAttribute(name = "wizard", binding = false) BorrowingWizardState wizard,
                           Model model) {
        if (!flow.canEnter(Step.COPY, wizard)) {
            return flow.nextStep(wizard).redirect();
        }
        model.addAttribute("copies", copyService.listAvailable());
        return Step.COPY.view();
    }

    @PostMapping("/borrow/copy")
    public String chooseCopy(@RequestParam Long copyId,
                             @ModelAttribute(name = "wizard", binding = false) BorrowingWizardState wizard,
                             RedirectAttributes redirect) {
        if (!reserveCopy(wizard, copyId)) {
            redirect.addFlashAttribute("error", COPY_RESERVED);
            return Step.COPY.redirect();
        }
        return flow.nextStep(wizard).redirect();
    }

    @GetMapping("/borrow/confirm")
    public String confirmStep(@ModelAttribute(name = "wizard", binding = false) BorrowingWizardState wizard,
                              Model model) {
        if (!flow.canEnter(Step.CONFIRM, wizard)) {
            return flow.nextStep(wizard).redirect();
        }
        model.addAttribute("reader", accountService.getAccount(wizard.getReaderId()));
        model.addAttribute("copy", copyService.getCopy(wizard.getCopyId()));
        return Step.CONFIRM.view();
    }

    @PostMapping("/borrow/confirm")
    public String confirm(@ModelAttribute(name = "wizard", binding = false) BorrowingWizardState wizard,
                          SessionStatus session, RedirectAttributes redirect) {
        if (!flow.canEnter(Step.CONFIRM, wizard)) {
            return flow.nextStep(wizard).redirect();
        }
        // Extends the reservation. Fails if it expired and someone else took the copy.
        if (!copyLocks.acquire(wizard.getCopyId(), wizard.getLockOwner())) {
            wizard.forgetCopy();
            redirect.addFlashAttribute("error", COPY_RESERVED);
            return flow.nextStep(wizard).redirect();
        }
        Long readerId = wizard.getReaderId();
        try {
            loanService.borrow(readerId, wizard.getCopyId());
        } catch (LoanRuleException e) {
            // The situation changed since the choice was made, e.g. someone took the copy.
            releaseCopy(wizard);
            redirect.addFlashAttribute("error", e.getMessage());
            return flow.nextStep(wizard).redirect();
        } catch (OptimisticLockingFailureException | DataIntegrityViolationException e) {
            // Two people confirmed at the same moment: same reader or same copy.
            releaseCopy(wizard);
            redirect.addFlashAttribute("error", "Someone changed the data in the meantime. Choose again.");
            return flow.nextStep(wizard).redirect();
        }
        releaseCopy(wizard);
        session.setComplete(); // removes the wizard from the session
        redirect.addFlashAttribute("message", "Book borrowed");
        redirect.addAttribute("readerId", readerId);
        return "redirect:/readers/{readerId}";
    }

    @PostMapping("/borrow/cancel")
    public String cancel(@ModelAttribute(name = "wizard", binding = false) BorrowingWizardState wizard,
                         SessionStatus session) {
        releaseCopy(wizard);
        session.setComplete();
        return "redirect:/catalog";
    }

    /** Locks the new copy first, then gives back the previous one. */
    private boolean reserveCopy(BorrowingWizardState wizard, Long copyId) {
        Long newCopyId = copyService.getCopy(copyId).id(); // 404 if there is no such copy
        if (!copyLocks.acquire(newCopyId, wizard.getLockOwner())) {
            return false;
        }
        if (!newCopyId.equals(wizard.getCopyId())) {
            releaseCopy(wizard);
        }
        wizard.chooseCopy(newCopyId);
        return true;
    }

    private void releaseCopy(BorrowingWizardState wizard) {
        if (wizard.getCopyId() != null) {
            copyLocks.release(wizard.getCopyId(), wizard.getLockOwner());
            wizard.forgetCopy();
        }
    }
}