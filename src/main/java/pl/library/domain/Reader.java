package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;

import java.util.Objects;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Library reader. Subclasses define borrowing limits.
 * Single Table Inheritance: all reader types share one table with a discriminator.
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "reader_type", length = 20)
public abstract class Reader extends DomainObject {

    @Column(name = "card_number", nullable = false, unique = true, length = 50)
    private String cardNumber;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String email;

    @OneToMany(mappedBy = "reader")
    private List<Loan> loans = new ArrayList<>();

    /** Required by JPA. */
    protected Reader() {
    }

    protected Reader(String cardNumber, String firstName, String lastName, String email) {
        this.cardNumber = Objects.requireNonNull(cardNumber, "cardNumber must not be null");
        this.firstName = Objects.requireNonNull(firstName, "firstName must not be null");
        this.lastName = Objects.requireNonNull(lastName, "lastName must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
    }

    /** Maximum number of copies borrowed at the same time. */
    public abstract int maxActiveLoans();

    /** Length of a single loan in days. */
    public abstract int loanPeriodDays();

    public String getCardNumber() {
        return cardNumber;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }
    public boolean canBorrow(LocalDate today) {
        return activeLoanCount() < maxActiveLoans() && !hasOverdueLoans(today);
    }

    /** The only way to create a loan, so the rules cannot be bypassed. */
    public Loan borrow(Copy copy, LocalDate today) {
        if (!canBorrow(today)) {
            throw new LoanRuleException("Loan limit reached or overdue loans exist");
        }
        Loan loan = new Loan(this, copy, today);
        loans.add(loan);
        return loan;
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    private long activeLoanCount() {
        return loans.stream().filter(Loan::isActive).count();
    }

    private boolean hasOverdueLoans(LocalDate today) {
        return loans.stream().anyMatch(loan -> loan.isOverdue(today));
    }
}