package alocaufsc.domain.notificationsystem;

import alocaufsc.domain.MarkableAsOld;
import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("notifications")
public class Notification implements Persistable<String>, MarkableAsOld {
    @Transient
    private boolean isNew = true;

    @Id
    private String id;

    @Column("recipient_id")
    private AggregateReference<User, String> recipientRef;

    @Column("event_id")
    private AggregateReference<Event, String> eventRef;

    private NotificationType type;
    private String message;
    private LocalDateTime createdAt;
    private boolean is_read;

    public Notification() {}

    public Notification(String id, AggregateReference<User, String> recipientRef, NotificationType type, String message,
                        AggregateReference<Event, String> eventRef, LocalDateTime createdAt, boolean read) {
        this.id = id;
        this.recipientRef = recipientRef;
        this.type = type;
        this.message = message;
        this.eventRef = eventRef;
        this.createdAt = createdAt;
        this.is_read = read;
    }

    public boolean isFor(User user) {
        return recipientRef != null && user != null && recipientRef.getId().equals(user.getId());
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @Override
    public void markAsOld() {
        isNew = false;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public AggregateReference<User, String> getRecipientRef() { return recipientRef; }
    public void setRecipientRef(AggregateReference<User, String> recipient) { this.recipientRef = recipient; }
    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public AggregateReference<Event, String> getEventRef() { return eventRef; }
    public void setEventRef(AggregateReference<Event, String> eventRef) { this.eventRef = eventRef; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isIs_read() { return is_read; }
    public void setIs_read(boolean is_read) { this.is_read = is_read; }
}