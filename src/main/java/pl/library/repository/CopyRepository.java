package pl.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.library.domain.Copy;

import java.util.Optional;

public interface CopyRepository extends JpaRepository<Copy, Long> {

    Optional<Copy> findByInventoryCode(String inventoryCode);
}