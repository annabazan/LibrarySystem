package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;

import java.util.Objects;

/**
 * Any item in the library catalogue.
 * Class Table Inheritance: common columns in catalog_item, specific ones in subclass tables.
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class CatalogItem extends DomainObject {

    @Column(nullable = false)
    private String title;

    @Column(name = "publication_year")
    private Integer publicationYear;

    /** Required by JPA. */
    protected CatalogItem() {
    }

    protected CatalogItem(String title, Integer publicationYear) {
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.publicationYear = publicationYear;
    }

    public String getTitle() {
        return title;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }
}