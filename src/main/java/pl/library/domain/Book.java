package pl.library.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;

import java.util.Objects;

/**
 * 
 * Book in the library catalogue (a title, not a physical copy).
 */
@Entity 
public class Book extends DomainObject{

    @Column(nullable = false)
    private String title;

    @Embedded 
    @AttributeOverride(name = "value", column = @Column(name = "isbn", nullable = false, unique = true))
    private Isbn isbn;
    @Column(name = "publication_year")
    private Integer publicationYear;

    /*Required by JPA */
    protected Book(){

    }

    public Book(String title, Isbn isbn, Integer publicationYear){
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.isbn = Objects.requireNonNull(isbn, "isbn must not be null");
        this.publicationYear = publicationYear;
    }

    public String getTitle(){
        return title;
    }

    public Isbn getIsbn(){
        return isbn;
    }

    public Integer getPublicationYear(){
        return publicationYear;
    }
    
    
}
