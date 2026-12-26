package pl.library.service;

import pl.library.domain.Money;

import java.time.LocalDate;
import java.util.List;

/** Everything the reader account page shows, read inside one transaction. */
public record AccountView(
        Long readerId,
        String fullName,
        String cardNumber,
        int maxActiveLoans,
        boolean canBorrow,
        Money totalFees,
        List<LoanView> activeLoans,
        List<LoanView> returnedLoans) {

    public record LoanView(
            Long id,
            Long version,
            String title,
            String inventoryCode,
            LocalDate borrowedOn,
            LocalDate dueOn,
            LocalDate returnedOn,
            int renewalCount,
            boolean overdue,
            String fee) {
    }
}