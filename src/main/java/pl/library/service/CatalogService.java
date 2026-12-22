package pl.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.library.domain.Book;
import pl.library.domain.BookMetadata;
import pl.library.domain.Isbn;
import pl.library.repository.BookRepository;
import pl.library.service.isbn.IsbnLookup;

/** Service Layer: use cases for the library catalogue. */
@Service
@Transactional
public class CatalogService {

    private final BookRepository books;
    private final IsbnLookup isbnLookup;

    public CatalogService(BookRepository books, IsbnLookup isbnLookup) {
        this.books = books;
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

    private Book createFromLookup(Isbn isbn) {
        BookMetadata metadata = isbnLookup.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("No book found for ISBN " + isbn));
        Book book = new Book(metadata.title(), isbn, metadata.publishYear());
        book.attachMetadata(metadata);
        return books.save(book);
    }
}