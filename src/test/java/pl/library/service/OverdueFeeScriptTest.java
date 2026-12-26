package pl.library.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import pl.library.TestcontainersConfiguration;
import pl.library.domain.Book;
import pl.library.domain.Copy;
import pl.library.domain.Loan;
import pl.library.domain.Reader;
import pl.library.domain.RegularReader;
import pl.library.repository.LoanRepository;
import pl.library.repository.NotificationRepository;
import pl.library.repository.ReaderRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class OverdueFeeScriptTest {

    @Autowired
    private OverdueFeeScript script;

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private ReaderRepository readers;

    @Autowired
    private LoanRepository loans;

    @Autowired
    private NotificationRepository notifications;

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private Clock clock;

    private Reader jan;
    private Copy copy;

    @BeforeEach
    void setUp() {
        Book book = catalogService.importBook("9780321127426");
        copy = catalogService.addCopy(book.getId(), "POEAA-1");
        jan = readers.save(new RegularReader("CARD-1", "Jan", "Nowak", "jan@example.com"));
    }

    @Test
    void savesTheSameFeeAsDomainModelAndNotifiesReader() {
        Loan loan = borrowedDaysAgo(20); // 14-day loan, so 6 days overdue

        assertThat(script.calculateFees()).isEqualTo(1);

        assertThat(savedFees()).containsExactly(new BigDecimal("3.00"));
        assertThat(loan.calculateFee(LocalDate.now(clock)).amount().amount()).isEqualTo("3.00");
        assertThat(notifications.findByReaderOrderByCreatedOnDesc(jan)).hasSize(1);
    }

    @Test
    void secondRunOnTheSameDayChangesNothing() {
        borrowedDaysAgo(20);

        script.calculateFees();
        script.calculateFees();

        assertThat(savedFees()).containsExactly(new BigDecimal("3.00"));
        assertThat(notifications.findByReaderOrderByCreatedOnDesc(jan)).hasSize(1);
    }

    @Test
    void feeGrowsNextDayWithoutSecondNotification() {
        borrowedDaysAgo(20);
        script.calculateFees();

        Clock tomorrow = Clock.offset(clock, Duration.ofDays(1));
        new OverdueFeeScript(jdbc, readers, notifications, tomorrow).calculateFees();

        assertThat(savedFees()).containsExactly(new BigDecimal("3.50"));
        assertThat(notifications.findByReaderOrderByCreatedOnDesc(jan)).hasSize(1);
    }

    @Test
    void loanOnTimeHasNoFee() {
        borrowedDaysAgo(3);

        assertThat(script.calculateFees()).isZero();
        assertThat(savedFees()).isEmpty();
    }

    /** The script reads the table with SQL, so the loan must be sent to the database first. */
    private Loan borrowedDaysAgo(int days) {
        return loans.saveAndFlush(jan.borrow(copy, LocalDate.now(clock).minusDays(days)));
    }

    private List<BigDecimal> savedFees() {
        return jdbc.sql("SELECT amount FROM loan_fee").query(BigDecimal.class).list();
    }
}