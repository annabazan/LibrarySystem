package pl.library.service;

/** One row of the catalogue list, ready for the view (no lazy associations). */
public record BookSummary(
        Long id,
        String title,
        String isbn,
        Integer publicationYear,
        String authors,
        long availableCopies,
        int totalCopies) {
}