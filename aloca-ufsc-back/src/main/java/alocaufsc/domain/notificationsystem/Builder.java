package alocaufsc.domain.notificationsystem;

import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import org.springframework.data.jdbc.core.mapping.AggregateReference;

import java.time.LocalDateTime;

public interface Builder {
    void reset();
    void setId(String Id);
    void setRecipient(AggregateReference<User, String> user);
    void setType(NotificationType type);
    void setMessage(String message);
    void setEventId(AggregateReference<Event, String> Id);
    void setCreatedAt(LocalDateTime now);
    void setRead();
}
