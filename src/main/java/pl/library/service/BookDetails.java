package pl.library.service;

import java.util.List;

/** Everything the book details page shows, read inside one transaction. */
public record BookDetails(
        Long id,
        String title,
        String isbn,
        Integer publicationYear,
        List<String> authors,
        String publisher,
        Integer numberOfPages,
        List<CopyView> copies) {

    public record CopyView(Long id, String inventoryCode, boolean available) {
    }
}