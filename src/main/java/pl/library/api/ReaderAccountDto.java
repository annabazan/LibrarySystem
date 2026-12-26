package pl.library.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Data Transfer Object: the whole reader account in one response.
 * Contains only simple types, so domain classes can change without breaking API clients.
 */
public record ReaderAccountDto(
        Long readerId,
        String fullName,
        String cardNumber,
        int maxActiveLoans,
        boolean canBorrow,
        BigDecimal totalFees,
        String currency,
        List<LoanDto> activeLoans,
        List<LoanDto> returnedLoans) {

    public record LoanDto(
            Long id,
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