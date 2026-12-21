package pl.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.library.domain.Reader;

import java.util.Optional;

public interface ReaderRepository extends JpaRepository<Reader, Long> {

    Optional<Reader> findByCardNumber(String cardNumber);
}