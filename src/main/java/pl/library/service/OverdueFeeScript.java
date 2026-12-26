package pl.library.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.library.domain.EmailNotification;
import pl.library.domain.Loan;
import pl.library.domain.Money;
import pl.library.domain.Reader;
import pl.library.repository.NotificationRepository;
import pl.library.repository.ReaderRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Transaction Script: the whole nightly job is one procedure, read from top to bottom.
 * A simple batch job does not need the domain model: it reads rows, counts and writes rows.
 */
@Service
public class OverdueFeeScript {

    private static final Logger log = LoggerFactory.getLogger(OverdueFeeScript.class);

    private final JdbcClient jdbc;
    private final ReaderRepository readers;
    private final NotificationRepository notifications;
    private final Clock clock;

    public OverdueFeeScript(JdbcClient jdbc, ReaderRepository readers,
                            NotificationRepository notifications, Clock clock) {
        this.jdbc = jdbc;
        this.readers = readers;
        this.notifications = notifications;
        this.clock = clock;
    }

    /** One row of the query below. */
    record OverdueLoan(Long loanId, Long readerId, String title, LocalDate dueOn, LocalDate lastDay,
                       boolean alreadyCharged) {
    }

    /**
     * Safe to run many times a day: fees are overwritten, not added, and the reader is notified once per loan.
     *
     * @return number of loans with a fee
     */
    @Scheduled(cron = "${library.fees.cron}")
    @Transactional
    public int calculateFees() {
        LocalDate today = LocalDate.now(clock);

        // 1. Find overdue loans, also the returned ones: their fee stops at the return date.
        List<OverdueLoan> overdueLoans = jdbc.sql("""
                        SELECT l.id AS loan_id, l.reader_id, i.title, l.end_date AS due_on,
                               COALESCE(l.returned_on, CAST(:today AS DATE)) AS last_day,
                               f.loan_id IS NOT NULL AS already_charged
                        FROM loan l
                        JOIN copy c ON c.id = l.copy_id
                        JOIN catalog_item i ON i.id = c.book_id
                        LEFT JOIN loan_fee f ON f.loan_id = l.id
                        WHERE COALESCE(l.returned_on, CAST(:today AS DATE)) > l.end_date
                        ORDER BY l.id
                        """)
                .param("today", today)
                .query(OverdueLoan.class)
                .list();

        for (OverdueLoan loan : overdueLoans) {
            // 2. Calculate the fee.
            int days = Math.toIntExact(ChronoUnit.DAYS.between(loan.dueOn(), loan.lastDay()));
            Money fee = Loan.DAILY_FEE.times(days);

            // 3. Save it, replacing the one from the previous night.
            jdbc.sql("""
                            INSERT INTO loan_fee (loan_id, days_overdue, amount, currency, calculated_on)
                            VALUES (:loanId, :days, :amount, :currency, :today)
                            ON CONFLICT (loan_id) DO UPDATE
                                SET days_overdue = excluded.days_overdue, amount = excluded.amount,
                                    currency = excluded.currency, calculated_on = excluded.calculated_on
                            """)
                    .param("loanId", loan.loanId())
                    .param("days", days)
                    .param("amount", fee.amount())
                    .param("currency", fee.currency().getCurrencyCode())
                    .param("today", today)
                    .update();

            // 4. Notify the reader, but only the first time.
            if (!loan.alreadyCharged()) {
                Reader reader = readers.findById(loan.readerId()).orElseThrow();
                notifications.save(new EmailNotification(reader, "Overdue book",
                        "\"" + loan.title() + "\" was due on " + loan.dueOn()
                                + ". The fee is " + Loan.DAILY_FEE + " per day.", today));
            }
        }

        log.info("Overdue fees calculated: {} loans", overdueLoans.size());
        return overdueLoans.size();
    }
}