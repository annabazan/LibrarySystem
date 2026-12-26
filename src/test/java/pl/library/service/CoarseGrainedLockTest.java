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
import pl.library.domain.RegularReader;
import pl.library.repository.BookRepository;
import pl.library.repository.LoanRepository;
import pl.library.repository.ReaderRepository;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Coarse-Grained Lock: one version (Reader's) protects the reader together with all loans.
 * Not @Transactional, because the version grows only at commit.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CoarseGrainedLockTest {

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
    private List<Long> copyIds;

    @BeforeEach
    void setUp() {
        Book book = new Book("Refactoring", new Isbn("9780134757599"), 2018);
        List<Copy> copies = Stream.of("LOCK-1", "LOCK-2", "LOCK-3", "LOCK-4").map(book::addCopy).toList();
        bookId = books.save(book).getId();
        copyIds = copies.stream().map(Copy::getId).toList();
        readerId = readers.save(new RegularReader("LOCK-CARD", "Jan", "Nowak", "jan@example.com")).getId();
    }

    /** Nothing is rolled back here, so the test cleans up after itself. */
    @AfterEach
    void cleanUp() {
        loans.deleteAll(loans.findAllOfReader(readerId));
        readers.deleteById(readerId);
        books.deleteById(bookId);
    }

    @Test
    void everyLoanChangeRaisesReaderVersion() {
        Long start = readerVersion();

        Long loanId = loanService.borrow(readerId, copyIds.get(0)).getId();
        assertThat(readerVersion()).isEqualTo(start + 1);

        loanService.renew(loanId);
        assertThat(readerVersion()).isEqualTo(start + 2);

        loanService.returnCopy(loanId);
        assertThat(readerVersion()).isEqualTo(start + 3);
    }

    /** Without the shared version both loans would be saved: they are different, new rows. */
    @Test
    void twoSimultaneousLoansCannotExceedLimit() {
        loanService.borrow(readerId, copyIds.get(0));
        loanService.borrow(readerId, copyIds.get(1)); // 2 of 3, one place left

        TransactionTemplate first = new TransactionTemplate(transactionManager);
        TransactionTemplate second = new TransactionTemplate(transactionManager);
        second.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        assertThatThrownBy(() -> first.executeWithoutResult(status -> {
            loanService.borrow(readerId, copyIds.get(2));
            // Before the first transaction commits, the second one takes the last place.
            second.executeWithoutResult(inner -> loanService.borrow(readerId, copyIds.get(3)));
        })).isInstanceOf(OptimisticLockingFailureException.class);

        assertThat(loans.findAllOfReader(readerId)).filteredOn(Loan::isActive).hasSize(3);
    }

    private Long readerVersion() {
        return readers.findById(readerId).orElseThrow().getVersion();
    }
}