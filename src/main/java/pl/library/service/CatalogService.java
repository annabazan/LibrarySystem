package pl.library.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.library.domain.Author;
import pl.library.domain.Book;
import pl.library.domain.BookMetadata;
import pl.library.domain.Copy;
import pl.library.domain.Isbn;
import pl.library.repository.AuthorRepository;
import pl.library.repository.BookRepository;
import pl.library.repository.BookSpecifications;
import pl.library.repository.CatalogQuery;
import pl.library.repository.LoanRepository;
import pl.library.service.isbn.IsbnLookup;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Service Layer: use cases for the library catalogue. */
@Service
@Transactional
public class CatalogService {

    private final BookRepository books;
    private final AuthorRepository authors;
    private final LoanRepository loans;
    private final IsbnLookup isbnLookup;

    public CatalogService(BookRepository books, AuthorRepository authors,
                          LoanRepository loans, IsbnLookup isbnLookup) {
        this.books = books;
        this.authors = authors;
        this.loans = loans;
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

    public Copy addCopy(Long bookId, String inventoryCode) {
        Copy copy = findBook(bookId).addCopy(inventoryCode);
        books.flush(); // assigns the copy id now
        return copy;
    }

    /** Finds books matching the Query Object, sorted by title. */
    @Transactional(readOnly = true)
    public List<Book> search(CatalogQuery query) {
        return books.findAll(BookSpecifications.matching(query), Sort.by("title"));
    }

    /** Same search, mapped to rows for the catalogue page. */
    @Transactional(readOnly = true)
    public List<BookSummary> browse(CatalogQuery query) {
        return search(query).stream().map(this::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public BookDetails getDetails(Long bookId) {
        Book book = findBook(bookId);
        Optional<BookMetadata> metadata = book.getMetadata();
        List<BookDetails.CopyView> copies = book.getCopies().stream()
                .sorted(Comparator.comparing(Copy::getInventoryCode))
                .map(copy -> new BookDetails.CopyView(copy.getId(), copy.getInventoryCode(), isAvailable(copy)))
                .toList();
        return new BookDetails(
                book.getId(),
                book.getTitle(),
                book.getIsbn().value(),
                book.getPublicationYear(),
                authorNames(book),
                metadata.map(BookMetadata::publisher).orElse(null),
                metadata.map(BookMetadata::numberOfPages).orElse(null),
                copies);
    }

    private BookSummary toSummary(Book book) {
        long available = book.getCopies().stream().filter(this::isAvailable).count();
        return new BookSummary(
                book.getId(),
                book.getTitle(),
                book.getIsbn().value(),
                book.getPublicationYear(),
                String.join(", ", authorNames(book)),
                available,
                book.getCopies().size());
    }

    private boolean isAvailable(Copy copy) {
        return !loans.existsByCopyIdAndReturnedOnIsNull(copy.getId());
    }

    private static List<String> authorNames(Book book) {
        return book.getAuthors().stream()
                .sorted(Comparator.comparing(Author::getLastName))
                .map(Author::getFullName)
                .map(String::trim)
                .toList();
    }

    private Book findBook(Long bookId) {
        return books.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book not found: " + bookId));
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