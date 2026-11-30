package alocaufsc.domain.notificationsystem;

import alocaufsc.domain.allocationsystem.Allocation;
import alocaufsc.domain.entities.Entity;
import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import alocaufsc.technicalservices.persistence.FacadeDbRest;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class NotificationService {
    private final FacadeDbRest facadeDbRest;

    // TODO: Rever o padrão de projeto
    private final NotificationDirector notificationDirector;

    public NotificationService(FacadeDbRest facadeDbRest, NotificationDirector notificationDirector) {
        this.facadeDbRest = facadeDbRest;
        this.notificationDirector = notificationDirector;
    }

    public void notifyAllocationApproved(Allocation allocation, Event event) {
        AppNotificationBuilder appNotificationBuilder = new AppNotificationBuilder();
        notificationDirector.buildAllocationApproved(appNotificationBuilder, allocation, event);
        facadeDbRest.saveNotification(appNotificationBuilder.getNotification());
    }

    public void notifyAllocationRefused(Allocation allocation, Event event) {
        AppNotificationBuilder appNotificationBuilder = new AppNotificationBuilder();
        notificationDirector.buildAllocationRefused(appNotificationBuilder, allocation, event);
        facadeDbRest.saveNotification(appNotificationBuilder.getNotification());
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

    public Notification notify(User recipient, NotificationType type, String message, String eventId) {
        Notification notification = new Notification(UUID.randomUUID().toString(), AggregateReference.to(recipient.getId()),
                type, message, AggregateReference.to(eventId), LocalDateTime.now(), false);
        return facadeDbRest.saveNotification(notification);
    }

    public Notification notify(User recipient, String message, String eventId) {
        return notify(recipient, NotificationType.GENERAL, message, eventId);
    }

    public void notifyOnce(User recipient, NotificationType type, String message, String eventId) {
        boolean alreadySent = facadeDbRest.findNotificationsByRecipient(recipient.getId()).stream()
                .anyMatch(n -> n.getType() == type && Objects.equals(n.getEventRef(), eventId));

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
}