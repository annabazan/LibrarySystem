package pl.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.library.domain.Author;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}