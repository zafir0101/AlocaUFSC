package alocaufsc.domain.notificationsystem;

import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import org.springframework.data.jdbc.core.mapping.AggregateReference;

import java.time.LocalDateTime;

/**
 * Builder concreto: constrói notificações exibidas dentro da aplicação.
 */
public class AppNotificationBuilder implements NotificationBuilder {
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
        notification.setId(id);
    }

    @Override
    public void setRecipient(AggregateReference<User, String> user) {
        notification.setRecipientRef(user);
    }

    @Override
    public void setType(NotificationType type) {
        notification.setType(type);
    }

    @Override
    public void setMessage(String message) {
        notification.setMessage(message);
    }

    @Override
    public void setEventId(AggregateReference<Event, String> eventId) {
        notification.setEventRef(eventId);
    }

    @Override
    public void setCreatedAt(LocalDateTime createdAt) {
        notification.setCreatedAt(createdAt);
    }

    @Override
    public void setRead(boolean read) {
        notification.setIs_read(read);
    }

    @Override
    public Notification build() {
        if (notification.getId() == null || notification.getRecipientRef() == null
                || notification.getType() == null || notification.getMessage() == null
                || notification.getCreatedAt() == null) {
            throw new IllegalStateException("Notificação incompleta: id, destinatário, tipo, mensagem e data são obrigatórios.");
        }
        Notification result = notification;
        reset();
        return result;
    }
}