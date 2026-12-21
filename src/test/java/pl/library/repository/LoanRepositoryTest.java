package pl.library.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import pl.library.TestcontainersConfiguration;
import pl.library.domain.Book;
import pl.library.domain.Copy;
import pl.library.domain.DateRange;
import pl.library.domain.Isbn;
import pl.library.domain.Loan;
import pl.library.domain.Reader;
import pl.library.domain.RegularReader;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class LoanRepositoryTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 3, 1);

    @Autowired
    private LoanRepository loans;

    @Autowired
    private BookRepository books;

    @Autowired
    private ReaderRepository readers;

    @Autowired
    private TestEntityManager entityManager;

    private Copy copy;
    private Reader jan;
    private Reader ewa;

    @BeforeEach
    void setUp() {
        Book book = new Book("Refactoring", new Isbn("9780134757599"), 2018);
        copy = book.addCopy("INV-1");
        books.save(book);
        jan = readers.save(new RegularReader("CARD-1", "Jan", "Nowak", "jan@example.com"));
        ewa = readers.save(new RegularReader("CARD-2", "Ewa", "Kowalska", "ewa@example.com"));
    }

    @Test
    void savesLoanWithEmbeddedPeriod() {
        Long id = loans.saveAndFlush(jan.borrow(copy, TODAY)).getId();
        entityManager.clear();

        Loan found = loans.findById(id).orElseThrow();

        assertThat(found.getPeriod()).isEqualTo(new DateRange(TODAY, TODAY.plusDays(14)));
        assertThat(found.isActive()).isTrue();
        assertThat(found.getReader().getLoans()).containsExactly(found);
    }

    @Test
    void databaseRejectsSecondActiveLoanOfSameCopy() {
        loans.saveAndFlush(jan.borrow(copy, TODAY));

        assertThatThrownBy(() -> loans.saveAndFlush(ewa.borrow(copy, TODAY)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void returnedCopyCanBeBorrowedAgain() {
        Loan first = loans.saveAndFlush(jan.borrow(copy, TODAY));
        first.returnCopy(TODAY.plusDays(1));
        loans.flush();

        Loan second = loans.saveAndFlush(ewa.borrow(copy, TODAY.plusDays(1)));

        assertThat(second.getId()).isNotNull();
    }
}