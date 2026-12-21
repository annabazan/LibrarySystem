package pl.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.library.domain.CatalogItem;

/** Polymorphic access to all kinds of catalogue items. */
public interface CatalogItemRepository extends JpaRepository<CatalogItem, Long> {
}