package alocaufsc.domain.eventsystem;

import alocaufsc.domain.MarkableAsOld;
import alocaufsc.domain.entities.User;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * Inscrição de um usuário em um evento. É um Aggregate separado de {@link Event}:
 * referencia o evento e o usuário apenas por ID.
 */
@Table("registrations")
public class Registration implements Persistable<String>, MarkableAsOld {
    @Transient
    private boolean isNew = true;

    @Id
    private String id;

    @Column("event_id")
    private AggregateReference<Event, String> eventRef;

    @Column("user_id")
    private AggregateReference<User, String> userRef;

    private LocalDateTime registeredAt;

    public Registration() {}

    public Registration(String id, AggregateReference<Event, String> eventRef, AggregateReference<User, String> userRef,
                        LocalDateTime registeredAt) {
        this.id = id;
        this.eventRef = eventRef;
        this.userRef = userRef;
        this.registeredAt = registeredAt;
    }

    public boolean belongsTo(User user) {
        return userRef != null && user != null && userRef.getId().equals(user.getId());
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
    public AggregateReference<Event, String> getEventRef() { return eventRef; }
    public void setEventRef(AggregateReference<Event, String> eventRef) { this.eventRef = eventRef; }
    public AggregateReference<User, String> getUserRef() { return userRef; }
    public void setUserRef(AggregateReference<User, String> userRef) { this.userRef = userRef; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
}
