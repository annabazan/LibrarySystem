package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.util.Objects;

@Entity
public class EmailNotification extends Notification {

    @Column(name = "email_address", nullable = false)
    private String emailAddress;

    @Column(nullable = false)
    private String subject;

    /** Required by JPA. */
    protected EmailNotification() {
    }

    public EmailNotification(Reader reader, String subject, String message, LocalDate createdOn) {
        super(reader, message, createdOn);
        this.emailAddress = reader.getEmail();
        this.subject = Objects.requireNonNull(subject, "subject must not be null");
    }

    @Override
    public String recipient() {
        return emailAddress;
    }

    public String getSubject() {
        return subject;
    }
}