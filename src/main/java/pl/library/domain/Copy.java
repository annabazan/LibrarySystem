package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.util.Objects;

/**
 * Physical copy of a book. Dependent of Book: created and removed only through it.
 */
@Entity
public class Copy extends DomainObject {

    @Column(name = "inventory_code", nullable = false, unique = true, length = 50)
    private String inventoryCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    /** Required by JPA. */
    protected Copy() {
    }

    /** Package-private: use Book.addCopy(). */
    Copy(Book book, String inventoryCode) {
        this.book = Objects.requireNonNull(book, "book must not be null");
        this.inventoryCode = Objects.requireNonNull(inventoryCode, "inventoryCode must not be null");
    }

    public String getInventoryCode() {
        return inventoryCode;
    }

    public Book getBook() {
        return book;
    }
}