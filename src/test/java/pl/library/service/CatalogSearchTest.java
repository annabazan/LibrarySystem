package pl.library.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import pl.library.TestcontainersConfiguration;
import pl.library.domain.Book;
import pl.library.domain.Reader;
import pl.library.domain.RegularReader;
import pl.library.repository.CatalogQuery;
import pl.library.repository.ReaderRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class CatalogSearchTest {

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private LoanService loanService;

    @Autowired
    private ReaderRepository readers;

    private Book refactoring;

    @BeforeEach
    void setUp() {
        catalogService.importBook("9780321127426").addCopy("INV-POEAA-1");   // PoEAA, Fowler, 2002
        refactoring = catalogService.importBook("9780134757599");          // Refactoring, Fowler, 2018
        refactoring.addCopy("INV-REF-1");
        catalogService.importBook("9780201633610").addCopy("INV-GOF-1");     // Design Patterns, 1994
        catalogService.importBook("9780132350884");                         // Clean Code, 2008, no copies
    }

    @Test
    void emptyQueryReturnsAllBooksSortedByTitle() {
        assertThat(titles(CatalogQuery.all())).containsExactly(
                "Clean Code", "Design Patterns",
                "Patterns of Enterprise Application Architecture", "Refactoring");
    }

    @Test
    void findsByTitleFragmentIgnoringCase() {
        assertThat(titles(new CatalogQuery("PATTERNS", null, null, null, false)))
                .containsExactly("Design Patterns", "Patterns of Enterprise Application Architecture");
    }

    @Test
    void findsByAuthorName() {
        assertThat(titles(new CatalogQuery(null, "fowler", null, null, false)))
                .containsExactly("Patterns of Enterprise Application Architecture", "Refactoring");
    }

    @Test
    void combinesCriteriaWithAnd() {
        assertThat(titles(new CatalogQuery(null, "fowler", 2010, null, false)))
                .containsExactly("Refactoring");
        assertThat(titles(new CatalogQuery(null, null, 1990, 2005, false)))
                .containsExactly("Design Patterns", "Patterns of Enterprise Application Architecture");
    }

    @Test
    void availableOnlySkipsBooksWithoutFreeCopy() {
        Reader jan = readers.save(new RegularReader("CARD-1", "Jan", "Nowak", "jan@example.com"));
        loanService.borrow(jan.getId(), refactoring.getCopies().get(0).getId());

        assertThat(titles(new CatalogQuery(null, null, null, null, true)))
                .containsExactly("Design Patterns", "Patterns of Enterprise Application Architecture");
    }

    private List<String> titles(CatalogQuery query) {
        return catalogService.search(query).stream().map(Book::getTitle).toList();
    }
}