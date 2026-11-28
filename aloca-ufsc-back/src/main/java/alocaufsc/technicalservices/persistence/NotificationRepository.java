package alocaufsc.technicalservices.persistence;

import alocaufsc.domain.notificationsystem.Notification;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends CrudRepository<Notification, String> {
    List<Notification> findByRecipientRef(String recipientId);
}
