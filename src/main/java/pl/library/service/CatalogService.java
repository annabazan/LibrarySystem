package pl.library.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.library.domain.Author;
import pl.library.domain.Book;
import pl.library.domain.BookMetadata;
import pl.library.domain.Isbn;
import pl.library.repository.AuthorRepository;
import pl.library.repository.BookRepository;
import pl.library.repository.BookSpecifications;
import pl.library.repository.CatalogQuery;
import pl.library.service.isbn.IsbnLookup;

import java.util.List;

/** Service Layer: use cases for the library catalogue. */
@Service
@Transactional
public class CatalogService {

    private final BookRepository books;
    private final AuthorRepository authors;
    private final IsbnLookup isbnLookup;

    public CatalogService(BookRepository books, AuthorRepository authors, IsbnLookup isbnLookup) {
        this.books = books;
        this.authors = authors;
        this.isbnLookup = isbnLookup;
    }

    /**
     * Adds a book to the catalogue using data found by ISBN.
     * If the book is already there, returns the existing one.
     */
    public Book importBook(String isbnText) {
        Isbn isbn = new Isbn(isbnText);
        return books.findByIsbn(isbn).orElseGet(() -> createFromLookup(isbn));
    }

    /** Finds books matching the Query Object, sorted by title. */
    @Transactional(readOnly = true)
    public List<Book> search(CatalogQuery query) {
        return books.findAll(BookSpecifications.matching(query), Sort.by("title"));
    }

    private Book createFromLookup(Isbn isbn) {
        BookMetadata metadata = isbnLookup.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("No book found for ISBN " + isbn));
        Book book = new Book(metadata.title(), isbn, metadata.publishYear());
        book.attachMetadata(metadata);
        metadata.authors().forEach(name -> book.addAuthor(findOrCreateAuthor(name)));
        return books.save(book);
    }

    /** "Erich Gamma" -> first name "Erich", last name "Gamma". */
    private Author findOrCreateAuthor(String fullName) {
        String name = fullName.trim();
        int lastSpace = name.lastIndexOf(' ');
        String firstName = lastSpace < 0 ? "" : name.substring(0, lastSpace);
        String lastName = lastSpace < 0 ? name : name.substring(lastSpace + 1);
        return authors.findByFirstNameAndLastName(firstName, lastName)
                .orElseGet(() -> authors.save(new Author(firstName, lastName)));
    }
}