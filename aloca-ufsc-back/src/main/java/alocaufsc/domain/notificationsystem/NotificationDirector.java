package alocaufsc.domain.notificationsystem;

import alocaufsc.domain.allocationsystem.Allocation;
import alocaufsc.domain.allocationsystem.Venue;
import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import alocaufsc.technicalservices.persistence.FacadeDbRest;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.NoSuchElementException;
import java.util.UUID;

@Component
public class NotificationDirector {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private FacadeDbRest facadeDbRest;

    NotificationDirector(FacadeDbRest facadeDbRest) { this.facadeDbRest = facadeDbRest; }

    public void buildAllocationApproved(Builder builder, Allocation allocation, Event event) {
        Venue venue = facadeDbRest.findVenueById(allocation.getVenueRef().getId())
                .orElseThrow(() -> new NoSuchElementException("A alocação não possui espaço físico."));
        String message = "Seu pedido de alocação do evento \"" + event.getTitle() + "\" foi aprovado: "
                + venue.getName() + " (" + venue.getLocation() + "), "
                + allocation.getStart().format(FMT) + " a " + allocation.getEndTime().format(FMT) + ".";

        populateBase(builder, allocation, event, NotificationType.ALLOCATION_APPROVED, message);
    }

    public void buildAllocationRefused(Builder builder, Allocation allocation, Event event) {
        Venue venue = facadeDbRest.findVenueById(allocation.getVenueRef().getId())
                .orElseThrow(() -> new NoSuchElementException("A alocação não possui espaço físico."));
        String message = "Seu pedido de alocação do evento \"" + event.getTitle() + "\" em "
                + venue.getName() + " foi recusado.";
        if (allocation.getRejectionReason() != null) {
            message += " Motivo: " + allocation.getRejectionReason();
        }

        populateBase(builder, allocation, event, NotificationType.ALLOCATION_REFUSED, message);
    }

    private void populateBase(Builder builder, Allocation allocation, Event event, NotificationType type, String message) {
        User requester = facadeDbRest.findUserById(allocation.getRequesterRef().getId())
                .orElseThrow(() -> new NoSuchElementException("Requisitante não encontrado."));

        builder.reset();
        builder.setId(UUID.randomUUID().toString());
        builder.setRecipient(AggregateReference.to(requester.getId()));
        builder.setType(type);
        builder.setMessage(message);
        builder.setEventId(AggregateReference.to(event.getId()));
        builder.setCreatedAt(LocalDateTime.now());
        builder.setRead();
    }
}
