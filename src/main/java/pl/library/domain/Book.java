package pl.library.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;

import java.util.Objects;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;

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
    @ManyToMany
    @JoinTable(name = "book_author",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id"))
    private Set<Author> authors = new HashSet<>();
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Copy> copies = new ArrayList<>();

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

        public void addAuthor(Author author) {
        authors.add(Objects.requireNonNull(author, "author must not be null"));
    }

    public Set<Author> getAuthors() {
        return Collections.unmodifiableSet(authors);
    }
    
    public Copy addCopy(String inventoryCode) {
        Copy copy = new Copy(this, inventoryCode);
        copies.add(copy);
        return copy;
    }

    public void removeCopy(Copy copy) {
        copies.remove(copy);
    }

    public List<Copy> getCopies() {
        return Collections.unmodifiableList(copies);
    }
}
