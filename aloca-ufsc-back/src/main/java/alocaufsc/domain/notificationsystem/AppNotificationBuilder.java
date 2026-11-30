package alocaufsc.domain.notificationsystem;

import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import org.springframework.data.jdbc.core.mapping.AggregateReference;

import java.time.LocalDateTime;

public class AppNotificationBuilder implements Builder {
    private Notification notification;

    AppNotificationBuilder() {
       reset();
    }

    @Override
    public void reset() {
       this.notification = new Notification();
    }

    @Override
    public void setId(String id) {
       this.notification.setId(id);
    }

    @Override
    public void setRecipient(AggregateReference<User, String> user) {
        this.notification.setRecipientRef(user);
    }

    @Override
    public void setType(NotificationType type) {
        this.notification.setType(type);
    }

    @Override
    public void setMessage(String message) {
        this.notification.setMessage(message);
    }

    @Override
    public void setEventId(AggregateReference<Event, String> id) {
        this.notification.setEventRef(id);
    }

    @Override
    public void setCreatedAt(LocalDateTime date) {
        this.notification.setCreatedAt(date);
    }

    @Override
    public void setRead() {
       this.notification.setIs_read(false);
    }

    public Notification getNotification() {
        return notification;
    }
}
