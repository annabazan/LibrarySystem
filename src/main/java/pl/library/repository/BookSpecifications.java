package pl.library.repository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import pl.library.domain.Author;
import pl.library.domain.Book;
import pl.library.domain.Copy;
import pl.library.domain.Loan;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds a Specification (Criteria API predicate) from a CatalogQuery.
 * Each criterion is a small reusable Specification; they are combined with AND.
 */
public final class BookSpecifications {

    private BookSpecifications() {
    }

    public static Specification<Book> matching(CatalogQuery query) {
        List<Specification<Book>> specs = new ArrayList<>();
        if (hasText(query.title())) {
            specs.add(titleContains(query.title()));
        }
        if (hasText(query.author())) {
            specs.add(authorNameContains(query.author()));
        }
        if (query.yearFrom() != null) {
            specs.add(publishedFrom(query.yearFrom()));
        }
        if (query.yearTo() != null) {
            specs.add(publishedTo(query.yearTo()));
        }
        if (query.availableOnly()) {
            specs.add(hasAvailableCopy());
        }
        return Specification.allOf(specs);
    }

    public static Specification<Book> titleContains(String text) {
        return (book, query, cb) ->
                cb.like(cb.lower(book.get("title")), likePattern(text));
    }

    public static Specification<Book> authorNameContains(String text) {
        return (book, query, cb) -> {
            query.distinct(true);
            Join<Book, Author> author = book.join("authors");
            return cb.like(
                    cb.lower(cb.concat(cb.concat(author.get("firstName"), " "), author.get("lastName"))),
                    likePattern(text));
        };
    }

    public static Specification<Book> publishedFrom(int year) {
        return (book, query, cb) -> cb.greaterThanOrEqualTo(book.get("publicationYear"), year);
    }

    public static Specification<Book> publishedTo(int year) {
        return (book, query, cb) -> cb.lessThanOrEqualTo(book.get("publicationYear"), year);
    }

    /** At least one copy of the book has no active (not returned) loan. */
    public static Specification<Book> hasAvailableCopy() {
        return (book, query, cb) -> {
            Subquery<Long> activeLoan = query.subquery(Long.class);
            var loan = activeLoan.from(Loan.class);

            Subquery<Long> freeCopy = query.subquery(Long.class);
            var copy = freeCopy.from(Copy.class);

            activeLoan.select(loan.get("id")).where(
                    cb.equal(loan.get("copy"), copy),
                    cb.isNull(loan.get("returnedOn")));

            freeCopy.select(copy.get("id")).where(
                    cb.equal(copy.get("book"), book),
                    cb.not(cb.exists(activeLoan)));

            return cb.exists(freeCopy);
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String likePattern(String text) {
        return "%" + text.trim().toLowerCase() + "%";
    }
}