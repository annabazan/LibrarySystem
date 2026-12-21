package pl.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.library.domain.Notification;
import pl.library.domain.Reader;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByReaderOrderByCreatedOnDesc(Reader reader);
}