package pl.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.library.domain.Author;

import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    Optional<Author> findByFirstNameAndLastName(String firstName, String lastName);
}