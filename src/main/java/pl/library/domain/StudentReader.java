package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.Objects;

@Entity
@DiscriminatorValue("STUDENT")
public class StudentReader extends Reader {

    /** Nullable in the shared table, required here and by a CHECK constraint. */
    @Column(name = "student_number", length = 20)
    private String studentNumber;

    /** Required by JPA. */
    protected StudentReader() {
    }

    public StudentReader(String cardNumber, String firstName, String lastName, String email,
                         String studentNumber) {
        super(cardNumber, firstName, lastName, email);
        this.studentNumber = Objects.requireNonNull(studentNumber, "studentNumber must not be null");
    }

    @Override
    public int maxActiveLoans() {
        return 5;
    }

    @Override
    public int loanPeriodDays() {
        return 30;
    }

    public String getStudentNumber() {
        return studentNumber;
    }
}