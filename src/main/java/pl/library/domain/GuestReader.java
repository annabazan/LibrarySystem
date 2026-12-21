package pl.library.domain;

import java.time.LocalDate;

/**
 * Special Case: a visitor who is not logged in. Used instead of null.
 * Deliberately not an entity, so it is never stored in the database.
 */
public class GuestReader extends Reader {

    public GuestReader() {
        super("GUEST", "Guest", "", "");
    }

    @Override
    public int maxActiveLoans() {
        return 0;
    }

    @Override
    public int loanPeriodDays() {
        return 0;
    }

    @Override
    public String getFullName() {
        return "Guest";
    }

    @Override
    public Loan borrow(Copy copy, LocalDate today) {
        throw new LoanRuleException("Guests must log in to borrow");
    }
}