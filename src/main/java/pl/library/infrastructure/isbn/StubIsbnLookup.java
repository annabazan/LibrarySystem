package pl.library.infrastructure.isbn;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import pl.library.domain.Isbn;
import pl.library.service.isbn.BookMetadata;
import pl.library.service.isbn.IsbnLookup;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service Stub: in-memory replacement for the Open Library gateway.
 * Fast, works offline and always gives the same answers, so tests and demos are predictable.
 */
@Component
@ConditionalOnProperty(name = "library.isbn.provider", havingValue = "stub", matchIfMissing = true)
public class StubIsbnLookup implements IsbnLookup {

    private static final Map<String, BookMetadata> BOOKS = Map.of(
            "9780321127426", new BookMetadata("Patterns of Enterprise Application Architecture",
                    List.of("Martin Fowler"), "Addison-Wesley", 2002, 533),
            "9780134757599", new BookMetadata("Refactoring",
                    List.of("Martin Fowler"), "Addison-Wesley", 2018, 448),
            "9780201633610", new BookMetadata("Design Patterns",
                    List.of("Erich Gamma", "Richard Helm", "Ralph Johnson", "John Vlissides"),
                    "Addison-Wesley", 1994, 395),
            "9780132350884", new BookMetadata("Clean Code",
                    List.of("Robert C. Martin"), "Prentice Hall", 2008, 464)
    );

    @Override
    public Optional<BookMetadata> findByIsbn(Isbn isbn) {
        return Optional.ofNullable(BOOKS.get(isbn.value()));
    }
}