package pl.library.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import pl.library.TestcontainersConfiguration;
import pl.library.domain.Book;
import pl.library.domain.Isbn;

import jakarta.persistence.PersistenceUnitUtil;
import pl.library.domain.Author;

import pl.library.domain.Copy;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class BookRepositoryTest {

    private static final Isbn ISBN = new Isbn("9780321127426");

    @Autowired
    private BookRepository books;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AuthorRepository authors;

    @Test
    void savesAndFindsBookByIsbn() {
        books.saveAndFlush(newBook());
        entityManager.clear();

        Book found = books.findByIsbn(ISBN).orElseThrow();

        assertThat(found.getId()).isNotNull();
        assertThat(found.getTitle()).isEqualTo("Patterns of Enterprise Application Architecture");
        assertThat(found.getIsbn()).isEqualTo(ISBN);
        assertThat(found.getPublicationYear()).isEqualTo(2002);
    }

    @Test
    void returnsSameInstanceWithinPersistenceContext() {
        Long id = books.saveAndFlush(newBook()).getId();
        entityManager.clear();

        Book first = books.findById(id).orElseThrow();
        Book second = books.findById(id).orElseThrow();

        assertThat(first).isSameAs(second);
    }

    @Test
    void rejectsDuplicateIsbn() {
        books.saveAndFlush(newBook());

        assertThatThrownBy(() -> books.saveAndFlush(newBook()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private static Book newBook() {
        return new Book("Patterns of Enterprise Application Architecture", ISBN, 2002);
    }

    @Test
    void loadsAuthorsLazily() {
        Author fowler = authors.save(new Author("Martin", "Fowler"));
        Book book = newBook();
        book.addAuthor(fowler);
        Long id = books.saveAndFlush(book).getId();
        entityManager.clear();

        Book found = books.findById(id).orElseThrow();

        PersistenceUnitUtil util = entityManager.getEntityManager()
                .getEntityManagerFactory().getPersistenceUnitUtil();
        assertThat(util.isLoaded(found, "authors")).isFalse();
        assertThat(found.getAuthors()).extracting(Author::getFullName).containsExactly("Martin Fowler");
        assertThat(util.isLoaded(found, "authors")).isTrue();
    }

    @Test
    void savesCopiesTogetherWithBook() {
        Book book = newBook();
        book.addCopy("INV-001");
        book.addCopy("INV-002");
        Long id = books.saveAndFlush(book).getId();
        entityManager.clear();

        Book found = books.findById(id).orElseThrow();

        assertThat(found.getCopies()).extracting(Copy::getInventoryCode)
                .containsExactlyInAnyOrder("INV-001", "INV-002");
    }

    @Test
    void deletesCopyRemovedFromBook() {
        Book book = newBook();
        Copy copy = book.addCopy("INV-001");
        books.saveAndFlush(book);
        Long copyId = copy.getId();

        book.removeCopy(copy);
        books.flush();
        entityManager.clear();

        assertThat(entityManager.find(Copy.class, copyId)).isNull();
    }
}