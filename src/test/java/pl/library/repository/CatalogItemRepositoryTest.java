package pl.library.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import pl.library.TestcontainersConfiguration;
import pl.library.domain.Book;
import pl.library.domain.CatalogItem;
import pl.library.domain.Isbn;
import pl.library.domain.Magazine;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class CatalogItemRepositoryTest {

    @Autowired
    private CatalogItemRepository items;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void loadsDifferentItemTypesWithOneQuery() {
        items.save(new Book("Refactoring", new Isbn("9780134757599"), 2018));
        items.save(new Magazine("Example Magazine", "1234-5679", 3, 2026));
        items.flush();
        entityManager.clear();

        List<CatalogItem> found = items.findAll();

        assertThat(found).hasSize(2);
        assertThat(found).hasAtLeastOneElementOfType(Book.class);
        assertThat(found).hasAtLeastOneElementOfType(Magazine.class);
        assertThat(found).extracting(CatalogItem::getTitle)
                .containsExactlyInAnyOrder("Refactoring", "Example Magazine");
    }
}