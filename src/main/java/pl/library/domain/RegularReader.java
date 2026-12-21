package pl.library.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("REGULAR")
public class RegularReader extends Reader {

    /** Required by JPA. */
    protected RegularReader() {
    }

    public RegularReader(String cardNumber, String firstName, String lastName, String email) {
        super(cardNumber, firstName, lastName, email);
    }

    @Override
    public int maxActiveLoans() {
        return 3;
    }

    @Override
    public int loanPeriodDays() {
        return 14;
    }
}