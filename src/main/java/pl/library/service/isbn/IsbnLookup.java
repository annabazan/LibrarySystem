package pl.library.service.isbn;

import pl.library.domain.BookMetadata;
import pl.library.domain.Isbn;

import java.util.Optional;

/**
 * Separated Interface: defined next to the code that uses it,
 * implemented in the infrastructure package (stub or Open Library gateway).
 */
public interface IsbnLookup {

    /** Returns metadata for the ISBN, or empty if the book is unknown. */
    Optional<BookMetadata> findByIsbn(Isbn isbn);
}