package pl.library.service.isbn;

import java.util.List;
import java.util.Objects;

/** Book data found by ISBN in an external catalogue. */
public record BookMetadata(
        String title,
        List<String> authors,
        String publisher,
        Integer publishYear,
        Integer numberOfPages) {

    public BookMetadata {
        Objects.requireNonNull(title, "title must not be null");
        authors = authors == null ? List.of() : List.copyOf(authors);
    }
}