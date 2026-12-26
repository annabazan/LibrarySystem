package pl.library.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import pl.library.domain.Reader;

import java.util.Optional;

public interface ReaderRepository extends JpaRepository<Reader, Long> {

    Optional<Reader> findByCardNumber(String cardNumber);

    /**
     * Coarse-Grained Lock: Reader and all its loans share one version, the version of Reader.
     * It grows at commit even if no column of Reader has changed.
     */
    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @Query("select r from Reader r where r.id = :readerId")
    Optional<Reader> findAndLockWithLoans(Long readerId);
}