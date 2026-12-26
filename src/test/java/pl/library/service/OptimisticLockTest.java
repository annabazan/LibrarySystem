package pl.library.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import pl.library.TestcontainersConfiguration;
import pl.library.domain.Book;
import pl.library.domain.Copy;
import pl.library.domain.Isbn;
import pl.library.domain.Loan;
import pl.library.domain.Reader;
import pl.library.domain.RegularReader;
import pl.library.repository.BookRepository;
import pl.library.repository.LoanRepository;
import pl.library.repository.ReaderRepository;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Optimistic Offline Lock: two people change the same loan.
 * Not @Transactional, because the conflict appears only between separate, really committed transactions.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class OptimisticLockTest {

    @Autowired
    private LoanService loanService;

    @Autowired
    private BookRepository books;

    @Autowired
    private ReaderRepository readers;

    @Autowired
    private LoanRepository loans;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private Long bookId;
    private Long readerId;
    private Long loanId;

    @BeforeEach
    void setUp() {
        Book book = new Book("Refactoring", new Isbn("9780134757599"), 2018);
        Copy copy = book.addCopy("LOCK-1");
        bookId = books.save(book).getId();
        Reader jan = readers.save(new RegularReader("LOCK-CARD", "Jan", "Nowak", "jan@example.com"));
        readerId = jan.getId();
        loanId = loanService.borrow(readerId, copy.getId()).getId();
    }

    /** Nothing is rolled back here, so the test cleans up after itself. */
    @AfterEach
    void cleanUp() {
        loans.deleteById(loanId);
        readers.deleteById(readerId);
        books.deleteById(bookId);
    }

    @Test
    void secondOfTwoSimultaneousChangesIsRejected() {
        TransactionTemplate first = new TransactionTemplate(transactionManager);
        TransactionTemplate second = new TransactionTemplate(transactionManager);
        second.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        assertThatThrownBy(() -> first.executeWithoutResult(status -> {
            Loan seenByFirst = loans.findById(loanId).orElseThrow();

            // The second person reads the same version, renews and commits first.
            second.executeWithoutResult(inner -> loans.findById(loanId).orElseThrow().renew(LocalDate.now()));

            seenByFirst.renew(LocalDate.now());
        })).isInstanceOf(OptimisticLockingFailureException.class);

        assertThat(loans.findById(loanId).orElseThrow().getRenewalCount()).isEqualTo(1);
    }

    @Test
    void changeFromOutdatedPageIsRejected() {
        Long versionOnBothPages = loans.findById(loanId).orElseThrow().getVersion();

        loanService.renew(loanId, versionOnBothPages);

        assertThatThrownBy(() -> loanService.renew(loanId, versionOnBothPages))
                .isInstanceOf(OptimisticLockingFailureException.class);
        assertThat(loans.findById(loanId).orElseThrow().getRenewalCount()).isEqualTo(1);
    }
}