package alocaufsc.domain.eventsystem;

import alocaufsc.domain.entities.User;
import alocaufsc.domain.notificationsystem.NotificationService;
import alocaufsc.domain.notificationsystem.NotificationType;
import alocaufsc.technicalservices.persistence.FacadeDbRest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;

// cada lembrete é enviado uma vez só por evento.
@Service
public class EventReminderService {
    private final FacadeDbRest facadeDbRest;
    private final EventService eventService;
    private final NotificationService notificationService;

    public EventReminderService(FacadeDbRest facadeDbRest, EventService eventService,
                                NotificationService notificationService) {
        this.facadeDbRest = facadeDbRest;
        this.eventService = eventService;
        this.notificationService = notificationService;
    }

    // TODO: Refatorar essa parte
    @Scheduled(initialDelay = 5_000, fixedDelay = 600_000)
    public void sendReminders() {
        LocalDateTime now = LocalDateTime.now();
        for (Event event : facadeDbRest.findAllEvents()) {
            if (event.getStatus() == EventStatus.ACTIVE) {
                remindMissingVenue(event, now);
            } else if (event.getStatus() == EventStatus.SUSPENDED && !event.getPeriod().end().isAfter(now)) {
                User creator = facadeDbRest.findUserById(event.getCreatorRef().getId())
                        .orElseThrow(() -> new NoSuchElementException("Organizador inválido."));
                notificationService.notifyOnce(creator, NotificationType.EVENT_SUSPENDED_PAST_DATE,
                        "Seu evento suspenso \"" + event.getTitle() + "\" já passou da data. "
                                + "Edite a data para poder reativá-lo.", event.getId());
            }
        }
    }

    private void remindMissingVenue(Event event, LocalDateTime now) {
        User creator = facadeDbRest.findUserById(event.getCreatorRef().getId())
                .orElseThrow(() -> new NoSuchElementException("Organizador inválido."));

        LocalDateTime start = event.getPeriod().start();
        if (!start.isAfter(now)) return;

        EventStatus eventStatus = event.getStatus();
        if (eventStatus == EventStatus.ACTIVE) return;

        String situation = eventStatus == EventStatus.PENDING
                ? "o espaço ainda não foi confirmado."
                : "ainda não tem espaço definido.";
        Duration untilStart = Duration.between(now, start);

        if (untilStart.compareTo(Duration.ofHours(24)) <= 0) {
            notificationService.notifyOnce(creator, NotificationType.NO_VENUE_EVENT_1_DAY,
                    "Seu evento \"" + event.getTitle() + "\" começa em menos de 24 horas e " + situation, event.getId());
        } else if (untilStart.compareTo(Duration.ofDays(3)) <= 0) {
            notificationService.notifyOnce(creator, NotificationType.NO_VENUE_EVENT_3_DAYS,
                    "Seu evento \"" + event.getTitle() + "\" é em até 3 dias e " + situation, event.getId());
        }
    }
}