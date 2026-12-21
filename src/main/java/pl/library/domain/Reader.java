package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;

import java.util.Objects;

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
}