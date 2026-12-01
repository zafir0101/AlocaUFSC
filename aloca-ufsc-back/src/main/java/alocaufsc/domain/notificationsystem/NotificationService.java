package alocaufsc.domain.notificationsystem;

import alocaufsc.domain.allocationsystem.Allocation;
import alocaufsc.domain.allocationsystem.Venue;
import alocaufsc.domain.entities.Entity;
import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import alocaufsc.technicalservices.persistence.FacadeDbRest;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class NotificationService {
    private final FacadeDbRest facadeDbRest;
    private final NotificationDirector notificationDirector;

    public NotificationService(FacadeDbRest facadeDbRest, NotificationDirector notificationDirector) {
        this.facadeDbRest = facadeDbRest;
        this.notificationDirector = notificationDirector;
    }

    public void notifyAllocationApproved(Allocation allocation, Event event) {
        NotificationBuilder builder = new AppNotificationBuilder();
        notificationDirector.buildAllocationApproved(
                builder, findRequester(allocation), allocation, event, findVenue(allocation));
        facadeDbRest.saveNotification(builder.build());
    }

    public void notifyAllocationRefused(Allocation allocation, Event event) {
        NotificationBuilder builder = new AppNotificationBuilder();
        notificationDirector.buildAllocationRefused(
                builder, findRequester(allocation), allocation, event, findVenue(allocation));
        facadeDbRest.saveNotification(builder.build());
    }

    public Notification notify(User recipient, NotificationType type, String message, String eventId) {
        NotificationBuilder builder = new AppNotificationBuilder();
        notificationDirector.buildGeneric(builder, recipient, type, message, eventId);
        return facadeDbRest.saveNotification(builder.build());
    }

    public Notification notify(User recipient, String message, String eventId) {
        return notify(recipient, NotificationType.GENERAL, message, eventId);
    }

    public void notifyOnce(User recipient, NotificationType type, String message, String eventId) {
        boolean alreadySent = facadeDbRest.findNotificationsByRecipient(recipient.getId()).stream()
                .anyMatch(n -> n.getType() == type
                        && n.getEventRef() != null
                        && Objects.equals(n.getEventRef().getId(), eventId));

        if (!alreadySent) {
            notify(recipient, type, message, eventId);
        }
    }

    public void notifyRoles(Collection<Entity> roles, NotificationType type, String message, String eventId) {
        facadeDbRest.findAllUsers().stream()
                .filter(u -> u.getEntity() != Entity.MANAGER)
                .filter(u -> roles.contains(u.getEntity()))
                .forEach(u -> notify(u, type, message, eventId));
    }

    public List<Notification> getNotifications(User user) {
        return facadeDbRest.findNotificationsByRecipient(user.getId()).stream()
                .sorted(Comparator.comparing(Notification::getCreatedAt).reversed())
                .toList();
    }

    public long countUnread(User user) {
        return facadeDbRest.findNotificationsByRecipient(user.getId()).stream()
                .filter(n -> !n.isIs_read())
                .count();
    }

    public Notification markAsRead(User user, String notificationId) {
        Notification notification = getOwned(user, notificationId);
        notification.setIs_read(true);
        return facadeDbRest.saveNotification(notification);
    }

    public void markAllAsRead(User user) {
        facadeDbRest.findNotificationsByRecipient(user.getId()).forEach(n -> {
            n.setIs_read(true);
            facadeDbRest.saveNotification(n);
        });
    }

    public void delete(User user, String notificationId) {
        facadeDbRest.deleteNotification(getOwned(user, notificationId).getId());
    }

    public void deleteRead(User user) {
        facadeDbRest.findNotificationsByRecipient(user.getId()).stream()
                .filter(Notification::isIs_read)
                .forEach(n -> facadeDbRest.deleteNotification(n.getId()));
    }

    private Notification getOwned(User user, String notificationId) {
        return facadeDbRest.findNotificationById(notificationId)
                .filter(n -> n.isFor(user))
                .orElseThrow(() -> new NoSuchElementException("Notificação não encontrada."));
    }

    private Venue findVenue(Allocation allocation) {
        return facadeDbRest.findVenueById(allocation.getVenueRef().getId())
                .orElseThrow(() -> new NoSuchElementException("A alocação não possui espaço físico."));
    }

    private User findRequester(Allocation allocation) {
        return facadeDbRest.findUserById(allocation.getRequesterRef().getId())
                .orElseThrow(() -> new NoSuchElementException("Requisitante não encontrado."));
    }
}