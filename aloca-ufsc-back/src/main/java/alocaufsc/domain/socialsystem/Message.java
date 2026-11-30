package alocaufsc.domain.socialsystem;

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

/**
 * Mensagem privada trocada entre o organizador de um evento e um participante.
 * Referencia o evento, o remetente e o destinatário apenas por ID.
 *
 * <p>O domínio trabalha somente com o texto puro em {@code content}. A cifragem com
 * pgcrypto é responsabilidade da camada de persistência ({@code MessageRepository}).</p>
 */
@Table("messages")
public class Message implements Persistable<String>, MarkableAsOld {
    @Transient
    private boolean isNew = true;

    @Id
    private String id;

    @Column("event_id")
    private AggregateReference<Event, String> eventRef;

    @Column("sender_id")
    private AggregateReference<User, String> senderRef;

    @Column("recipient_id")
    private AggregateReference<User, String> recipientRef;

    private String content;
    private LocalDateTime sentAt;

    @Column("is_read")
    private boolean read;

    public Message() {}

    public Message(String id, AggregateReference<Event, String> eventRef, AggregateReference<User, String> senderRef,
                   AggregateReference<User, String> recipientRef, String content, LocalDateTime sentAt) {
        this.id = id;
        this.eventRef = eventRef;
        this.senderRef = senderRef;
        this.recipientRef = recipientRef;
        this.content = content;
        this.sentAt = sentAt;
        this.read = false;
    }

    public boolean isSentBy(User user) {
        return user != null && senderRef != null && senderRef.getId().equals(user.getId());
    }

    public boolean isAddressedTo(User user) {
        return user != null && recipientRef != null && recipientRef.getId().equals(user.getId());
    }

    public boolean involves(User user) {
        return isSentBy(user) || isAddressedTo(user);
    }

    /** ID do outro participante da conversa, do ponto de vista de {@code user}. */
    public String otherParticipantId(User user) {
        return isSentBy(user) ? recipientRef.getId() : senderRef.getId();
    }

    /** Confirmação de leitura: apenas o destinatário confirma. */
    public void confirmRead() {
        this.read = true;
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
    public AggregateReference<User, String> getSenderRef() { return senderRef; }
    public void setSenderRef(AggregateReference<User, String> senderRef) { this.senderRef = senderRef; }
    public AggregateReference<User, String> getRecipientRef() { return recipientRef; }
    public void setRecipientRef(AggregateReference<User, String> recipientRef) { this.recipientRef = recipientRef; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}
