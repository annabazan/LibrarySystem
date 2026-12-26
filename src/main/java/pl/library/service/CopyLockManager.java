package pl.library.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;

/**
 * Pessimistic Offline Lock: reserves a copy for one owner while they go through the wizard.
 * The lock is a row in copy_lock, so it lives longer than a database transaction.
 * It expires, so an abandoned wizard does not block the copy forever.
 */
@Service
@Transactional
public class CopyLockManager {

    private final JdbcClient jdbc;
    private final Clock clock;
    private final Duration duration;

    public CopyLockManager(JdbcClient jdbc, Clock clock,
                           @Value("${library.copy-lock.duration}") Duration duration) {
        this.jdbc = jdbc;
        this.clock = clock;
        this.duration = duration;
    }

    /**
     * Takes the lock, or extends it if the owner already has it.
     * One SQL statement, so two people cannot both succeed.
     *
     * @return false if someone else holds a lock that has not expired
     */
    public boolean acquire(Long copyId, String owner) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        int changedRows = jdbc.sql("""
                        INSERT INTO copy_lock (copy_id, owner, expires_at)
                        VALUES (:copyId, :owner, :expiresAt)
                        ON CONFLICT (copy_id) DO UPDATE
                            SET owner = excluded.owner, expires_at = excluded.expires_at
                            WHERE copy_lock.owner = excluded.owner OR copy_lock.expires_at <= :now
                        """)
                .param("copyId", copyId)
                .param("owner", owner)
                .param("expiresAt", now.plus(duration))
                .param("now", now)
                .update();
        return changedRows == 1;
    }

    /** Does nothing if the lock belongs to someone else. */
    public void release(Long copyId, String owner) {
        jdbc.sql("DELETE FROM copy_lock WHERE copy_id = :copyId AND owner = :owner")
                .param("copyId", copyId)
                .param("owner", owner)
                .update();
    }
}