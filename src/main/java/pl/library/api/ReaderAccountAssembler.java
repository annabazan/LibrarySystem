package pl.library.api;

import org.springframework.stereotype.Component;
import pl.library.service.AccountView;

import java.util.List;

/** Builds the DTO, so neither the service nor the DTO knows about the other one. */
@Component
public class ReaderAccountAssembler {

    public ReaderAccountDto toDto(AccountView account) {
        return new ReaderAccountDto(
                account.readerId(),
                account.fullName(),
                account.cardNumber(),
                account.maxActiveLoans(),
                account.canBorrow(),
                account.totalFees().amount(),
                account.totalFees().currency().getCurrencyCode(),
                toDtos(account.activeLoans()),
                toDtos(account.returnedLoans()));
    }

    private static List<ReaderAccountDto.LoanDto> toDtos(List<AccountView.LoanView> loans) {
        return loans.stream()
                .map(loan -> new ReaderAccountDto.LoanDto(
                        loan.id(),
                        loan.title(),
                        loan.inventoryCode(),
                        loan.borrowedOn(),
                        loan.dueOn(),
                        loan.returnedOn(),
                        loan.renewalCount(),
                        loan.overdue(),
                        loan.fee()))
                .toList();
    }
}