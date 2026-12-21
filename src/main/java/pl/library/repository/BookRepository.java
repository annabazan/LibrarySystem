package pl.library.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pl.library.domain.Book;
import pl.library.domain.Isbn;

/** Repository: collection-like access to books, hides persistence details. */
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(Isbn isbn);
}