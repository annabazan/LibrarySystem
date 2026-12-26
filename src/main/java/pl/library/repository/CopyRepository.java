package pl.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.library.domain.Copy;

import java.util.List;
import java.util.Optional;

public interface CopyRepository extends JpaRepository<Copy, Long> {

    Optional<Copy> findByInventoryCode(String inventoryCode);

    /** Copies without an active loan, together with their books. */
    @Query("""
            select c from Copy c
            join fetch c.book b
            where not exists (
                select l.id from Loan l where l.copy = c and l.returnedOn is null)
            order by b.title, c.inventoryCode
            """)
    List<Copy> findAllAvailable();
}