package alocaufsc.domain.notificationsystem;

import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import org.springframework.data.jdbc.core.mapping.AggregateReference;

import java.time.LocalDateTime;

/**
 * Interface do Builder: define os passos de construção de uma {@link Notification}.
 */
public interface NotificationBuilder {
    void reset();
    void setId(String id);
    void setRecipient(AggregateReference<User, String> user);
    void setType(NotificationType type);
    void setMessage(String message);
    void setEventId(AggregateReference<Event, String> eventId);
    void setCreatedAt(LocalDateTime createdAt);
    void setRead(boolean read);

    /** Valida e devolve o produto pronto, deixando o builder limpo para reutilização. */
    Notification build();
}