package alocaufsc.domain.notificationsystem;

import alocaufsc.domain.allocationsystem.Allocation;
import alocaufsc.domain.allocationsystem.Venue;
import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Director: conhece a "receita" (mensagem e atributos) de cada tipo de notificação.
 * Não acessa persistência: recebe os dados já resolvidos e apenas conduz o builder.
 */
@Component
public class NotificationDirector {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void buildAllocationApproved(NotificationBuilder builder, User requester,
                                        Allocation allocation, Event event, Venue venue) {
        String message = "Seu pedido de alocação do evento \"" + event.getTitle() + "\" foi aprovado: "
                + venue.getName() + " (" + venue.getLocation() + "), "
                + allocation.getStart().format(FMT) + " a " + allocation.getEndTime().format(FMT) + ".";

        populate(builder, requester, NotificationType.ALLOCATION_APPROVED, message, event.getId());
    }

    public void buildAllocationRefused(NotificationBuilder builder, User requester,
                                       Allocation allocation, Event event, Venue venue) {
        String message = "Seu pedido de alocação do evento \"" + event.getTitle() + "\" em "
                + venue.getName() + " foi recusado.";
        if (allocation.getRejectionReason() != null) {
            message += " Motivo: " + allocation.getRejectionReason();
        }

        populate(builder, requester, NotificationType.ALLOCATION_REFUSED, message, event.getId());
    }

    public void buildGeneric(NotificationBuilder builder, User recipient,
                             NotificationType type, String message, String eventId) {
        populate(builder, recipient, type, message, eventId);
    }

    private void populate(NotificationBuilder builder, User recipient,
                          NotificationType type, String message, String eventId) {
        builder.reset();
        builder.setId(UUID.randomUUID().toString());
        builder.setRecipient(AggregateReference.to(recipient.getId()));
        builder.setType(type);
        builder.setMessage(message);
        if (eventId != null) {
            builder.setEventId(AggregateReference.to(eventId));
        }
        builder.setCreatedAt(LocalDateTime.now());
        builder.setRead(false);
    }
}