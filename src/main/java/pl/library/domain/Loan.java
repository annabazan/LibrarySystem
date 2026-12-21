package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;
import java.util.Objects;

/** Loan of a single copy. Contains the rules for renewals, returns and overdue fees. */
@Entity
public class Loan extends DomainObject {

    public static final int MAX_RENEWALS = 2;
    public static final Money DAILY_FEE = Money.pln("0.50");

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "copy_id", nullable = false)
    private Copy copy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reader_id", nullable = false)
    private Reader reader;

    @Embedded
    private DateRange period;

    @Column(name = "returned_on")
    private LocalDate returnedOn;

    @Column(name = "renewal_count", nullable = false)
    private int renewalCount;

    /** Required by JPA. */
    protected Loan() {
    }

    /** Package-private: use Reader.borrow(), which checks the borrowing rules. */
    Loan(Reader reader, Copy copy, LocalDate today) {
        this.reader = Objects.requireNonNull(reader, "reader must not be null");
        this.copy = Objects.requireNonNull(copy, "copy must not be null");
        this.period = DateRange.startingOn(today, reader.loanPeriodDays());
    }

    public void renew(LocalDate today) {
        requireActive();
        if (isOverdue(today)) {
            throw new LoanRuleException("Overdue loan cannot be renewed");
        }
        if (renewalCount >= MAX_RENEWALS) {
            throw new LoanRuleException("Renewal limit reached: " + MAX_RENEWALS);
        }
        period = period.extendBy(reader.loanPeriodDays());
        renewalCount++;
    }

    public void returnCopy(LocalDate date) {
        requireActive();
        if (date.isBefore(period.start())) {
            throw new IllegalArgumentException("Return date is before loan start");
        }
        returnedOn = date;
    }

    /** Fee for overdue days. It stops growing once the copy is returned. */
    public Fee calculateFee(LocalDate today) {
        LocalDate lastDay = isActive() ? today : returnedOn;
        int days = Math.toIntExact(period.daysOverdue(lastDay));
        return days == 0 ? new NoFee() : new OverdueFee(days, DAILY_FEE);
    }

    public boolean isActive() {
        return returnedOn == null;
    }

    public boolean isOverdue(LocalDate today) {
        return isActive() && period.daysOverdue(today) > 0;
    }

    private void requireActive() {
        if (!isActive()) {
            throw new LoanRuleException("Loan is already closed");
        }
    }

    public Copy getCopy() {
        return copy;
    }

    public Reader getReader() {
        return reader;
    }

    public DateRange getPeriod() {
        return period;
    }

    public LocalDate getReturnedOn() {
        return returnedOn;
    }

    public int getRenewalCount() {
        return renewalCount;
    }
}