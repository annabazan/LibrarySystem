package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.util.Objects;

/** Author of one or more books. */
@Entity
public class Author extends DomainObject {

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    /** Required by JPA. */
    protected Author() {
    }

    public Author(String firstName, String lastName) {
        this.firstName = Objects.requireNonNull(firstName, "firstName must not be null");
        this.lastName = Objects.requireNonNull(lastName, "lastName must not be null");
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}