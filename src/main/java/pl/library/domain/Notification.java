package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Message for a reader.
 * Concrete Table Inheritance: each subclass has its own complete table, there is no parent table.
 */
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class Notification extends DomainObject {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reader_id", nullable = false)
    private Reader reader;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "created_on", nullable = false)
    private LocalDate createdOn;

    /** Required by JPA. */
    protected Notification() {
    }

    protected Notification(Reader reader, String message, LocalDate createdOn) {
        this.reader = Objects.requireNonNull(reader, "reader must not be null");
        this.message = Objects.requireNonNull(message, "message must not be null");
        this.createdOn = Objects.requireNonNull(createdOn, "createdOn must not be null");
    }

    /** Address or number the message is sent to. */
    public abstract String recipient();

    public Reader getReader() {
        return reader;
    }

    public String getMessage() {
        return message;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }
}