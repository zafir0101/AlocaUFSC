package alocaufsc.domain.socialsystem;

import alocaufsc.domain.MarkableAsOld;
import alocaufsc.domain.eventsystem.Event;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * Publicação do feed. É sempre atrelada a exatamente um {@link Event}, referenciado por ID.
 * Não guarda o criador: o organizador é obtido a partir do evento.
 */
@Table("publications")
public class Publication implements Persistable<String>, MarkableAsOld {
    @Transient
    private boolean isNew = true;

    @Id
    private String id;

    @Column("event_id")
    private AggregateReference<Event, String> eventRef;

    private String title;
    private String description;
    private String photoUrl;
    private LocalDateTime createdAt;

    public Publication() {}

    public Publication(String id, AggregateReference<Event, String> eventRef, String title, String description,
                       String photoUrl, LocalDateTime createdAt) {
        this.id = id;
        this.eventRef = eventRef;
        this.title = title;
        this.description = description;
        this.photoUrl = photoUrl;
        this.createdAt = createdAt;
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
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
