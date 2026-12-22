package pl.library.infrastructure.isbn;

import org.junit.jupiter.api.Test;
import pl.library.domain.Isbn;
import pl.library.service.isbn.BookMetadata;
import pl.library.service.isbn.IsbnLookup;

import static org.assertj.core.api.Assertions.assertThat;

class StubIsbnLookupTest {

    private final IsbnLookup lookup = new StubIsbnLookup();

    @Test
    void findsKnownBook() {
        BookMetadata metadata = lookup.findByIsbn(new Isbn("978-0-321-12742-6")).orElseThrow();

        assertThat(metadata.title()).isEqualTo("Patterns of Enterprise Application Architecture");
        assertThat(metadata.authors()).containsExactly("Martin Fowler");
        assertThat(metadata.publishYear()).isEqualTo(2002);
    }

    @Test
    void returnsEmptyForUnknownBook() {
        // valid checksum, but not in the stub
        assertThat(lookup.findByIsbn(new Isbn("9780000000002"))).isEmpty();
    }
}