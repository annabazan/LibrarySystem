package pl.library.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.web.bind.annotation.RequestParam;
import pl.library.domain.LoanRuleException;
import pl.library.service.AccountService;
import pl.library.service.LoanService;

/** Reader account pages: loans, fees, returning and renewing. */
@Controller
public class AccountController {

    private final AccountService accountService;
    private final LoanService loanService;

    public AccountController(AccountService accountService, LoanService loanService) {
        this.accountService = accountService;
        this.loanService = loanService;
    }

    @GetMapping("/readers")
    public String list(Model model) {
        model.addAttribute("readers", accountService.listReaders());
        return "account/readers";
    }

    @GetMapping("/readers/{readerId}")
    public String account(@PathVariable Long readerId, Model model) {
        model.addAttribute("account", accountService.getAccount(readerId));
        model.addAttribute("messages", accountService.listMessages(readerId));
        return "account/account";
    }

    @PostMapping("/readers/{readerId}/loans/{loanId}/return")
    public String returnCopy(@PathVariable Long readerId, @PathVariable Long loanId,
                             RedirectAttributes redirect) {
        return execute(readerId, redirect, "Book returned", () -> loanService.returnCopy(loanId));
    }

    @PostMapping("/readers/{readerId}/loans/{loanId}/renew")
    public String renew(@PathVariable Long readerId, @PathVariable Long loanId,
                        @RequestParam Long version, RedirectAttributes redirect) {
        return execute(readerId, redirect, "Loan renewed", () -> loanService.renew(loanId, version));
    }

    /** Runs the action, then redirects, so refreshing the page does not repeat the POST. */
    private String execute(Long readerId, RedirectAttributes redirect, String success, Runnable action) {
        try {
            action.run();
            redirect.addFlashAttribute("message", success);
        } catch (LoanRuleException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (OptimisticLockingFailureException e) {
            redirect.addFlashAttribute("error",
                    "Someone changed this loan in the meantime. Check the current data and try again.");
        }
        redirect.addAttribute("readerId", readerId);
        return "redirect:/readers/{readerId}";
    }
}