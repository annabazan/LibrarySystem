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

import java.time.Clock;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class CopyLockManagerTest {

    @Autowired
    private CopyLockManager locks;

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private Clock clock;

    private Long copyId;

    @BeforeEach
    void setUp() {
        Book book = catalogService.importBook("9780321127426");
        copyId = catalogService.addCopy(book.getId(), "POEAA-1").getId();
    }

    @Test
    void onlyOneOwnerAtATime() {
        assertThat(locks.acquire(copyId, "jan")).isTrue();
        assertThat(locks.acquire(copyId, "ewa")).isFalse();

        locks.release(copyId, "jan");
        assertThat(locks.acquire(copyId, "ewa")).isTrue();
    }

    @Test
    void ownerCanExtendOwnLock() {
        locks.acquire(copyId, "jan");

        assertThat(locks.acquire(copyId, "jan")).isTrue();
    }

    @Test
    void nobodyCanReleaseSomeoneElsesLock() {
        locks.acquire(copyId, "jan");

        locks.release(copyId, "ewa");

        assertThat(locks.acquire(copyId, "ewa")).isFalse();
    }

    @Test
    void expiredLockCanBeTakenOver() {
        locks.acquire(copyId, "jan");

        // The same table seen one day later: no waiting in the test.
        Clock tomorrow = Clock.offset(clock, Duration.ofDays(1));
        CopyLockManager locksTomorrow = new CopyLockManager(jdbc, tomorrow, Duration.ofMinutes(10));

        assertThat(locksTomorrow.acquire(copyId, "ewa")).isTrue();
    }
}