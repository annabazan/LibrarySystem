package pl.library.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.library.service.AccountService;
import pl.library.service.LoanService;

/**
 * Remote Facade: coarse-grained "my account" API over the fine-grained domain model.
 * Every operation returns the whole account, so the client needs one call, not many.
 * There are no business rules here, only delegation to the Service Layer.
 */
@RestController
@RequestMapping("/api")
public class AccountRestController {

    private final AccountService accountService;
    private final LoanService loanService;
    private final ReaderAccountAssembler assembler;

    public AccountRestController(AccountService accountService, LoanService loanService,
                                 ReaderAccountAssembler assembler) {
        this.accountService = accountService;
        this.loanService = loanService;
        this.assembler = assembler;
    }

    @GetMapping("/readers/{readerId}/account")
    public ReaderAccountDto account(@PathVariable Long readerId) {
        return assembler.toDto(accountService.getAccount(readerId));
    }

    @PostMapping("/loans/{loanId}/return")
    public ReaderAccountDto returnCopy(@PathVariable Long loanId) {
        return account(loanService.returnCopy(loanId).getReader().getId());
    }

    @PostMapping("/loans/{loanId}/renew")
    public ReaderAccountDto renew(@PathVariable Long loanId) {
        return account(loanService.renew(loanId).getReader().getId());
    }
}