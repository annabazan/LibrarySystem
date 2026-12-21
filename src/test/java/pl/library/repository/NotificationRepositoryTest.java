package pl.library.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import pl.library.TestcontainersConfiguration;
import pl.library.domain.EmailNotification;
import pl.library.domain.Notification;
import pl.library.domain.Reader;
import pl.library.domain.RegularReader;
import pl.library.domain.SmsNotification;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class NotificationRepositoryTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 3, 1);

    @Autowired
    private NotificationRepository notifications;

    @Autowired
    private ReaderRepository readers;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findsNotificationsFromBothTablesNewestFirst() {
        Reader reader = readers.save(new RegularReader("CARD-1", "Jan", "Nowak", "jan@example.com"));
        notifications.save(new EmailNotification(reader, "Reminder", "Loan ends soon", TODAY));
        notifications.save(new SmsNotification(reader, "500100200", "Loan is overdue", TODAY.plusDays(5)));
        notifications.flush();
        entityManager.clear();

        List<Notification> found = notifications.findByReaderOrderByCreatedOnDesc(reader);

        assertThat(found).hasSize(2);
        assertThat(found.get(0)).isInstanceOf(SmsNotification.class);
        assertThat(found.get(1)).isInstanceOf(EmailNotification.class);
        assertThat(found).extracting(Notification::recipient)
                .containsExactly("500100200", "jan@example.com");
    }
}