package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.util.Objects;

@Entity
public class SmsNotification extends Notification {

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    /** Required by JPA. */
    protected SmsNotification() {
    }

    public SmsNotification(Reader reader, String phoneNumber, String message, LocalDate createdOn) {
        super(reader, message, createdOn);
        this.phoneNumber = Objects.requireNonNull(phoneNumber, "phoneNumber must not be null");
    }

    @Override
    public String recipient() {
        return phoneNumber;
    }
}