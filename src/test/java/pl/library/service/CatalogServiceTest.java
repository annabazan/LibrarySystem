package pl.library.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import pl.library.TestcontainersConfiguration;
import pl.library.domain.Book;
import pl.library.domain.BookMetadata;
import pl.library.domain.Isbn;
import pl.library.repository.BookRepository;

import jakarta.persistence.EntityManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class CatalogServiceTest {

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private BookRepository books;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void importsBookWithMetadataFromIsbnLookup() {
        Long id = catalogService.importBook("978-0-321-12742-6").getId();
        entityManager.flush();
        entityManager.clear();

        Book book = books.findById(id).orElseThrow();
        BookMetadata metadata = book.getMetadata().orElseThrow();

        assertThat(book.getTitle()).isEqualTo("Patterns of Enterprise Application Architecture");
        assertThat(book.getPublicationYear()).isEqualTo(2002);
        assertThat(metadata.authors()).containsExactly("Martin Fowler");
        assertThat(metadata.publisher()).isEqualTo("Addison-Wesley");
    }

    @Test
    void storesMetadataAsJsonInOneColumn() {
        catalogService.importBook("9780201633610");
        entityManager.flush();

        String json = jdbc.queryForObject(
                "SELECT metadata FROM book WHERE isbn = ?", String.class, "9780201633610");

        assertThat(json)
                .contains("\"title\":\"Design Patterns\"")
                .contains("\"Erich Gamma\"")
                .contains("\"numberOfPages\":395");
    }

    @Test
    void importingSameIsbnTwiceReturnsExistingBook() {
        Book first = catalogService.importBook("9780132350884");
        Book second = catalogService.importBook("9780132350884");

        assertThat(second.getId()).isEqualTo(first.getId());
        assertThat(books.findByIsbn(new Isbn("9780132350884"))).isPresent();
    }

    @Test
    void rejectsIsbnUnknownToLookup() {
        assertThatThrownBy(() -> catalogService.importBook("9780000000002"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No book found");
    }
}