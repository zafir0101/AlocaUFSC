package alocaufsc.domain.eventsystem;

import alocaufsc.domain.Period;
import alocaufsc.domain.allocationsystem.*;
import alocaufsc.domain.entities.User;
import alocaufsc.technicalservices.persistence.FacadeDbRest;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class EventService {
    public static final int MAX_TITLE_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 1000;

    private final AllocationService allocationService;
    private final FacadeDbRest facadeDbRest;

    public EventService(FacadeDbRest facadeDbRest, AllocationService allocationService) {
        this.facadeDbRest = facadeDbRest;
        this.allocationService = allocationService;
    }

    public EventDetails createEvent(User u, EventInfo ie) {
        validate(ie);
        if (ie.period().start().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("O evento não pode começar no passado.");
        }
        checkDuplicate(u, null, ie);

        Event event = new Event(UUID.randomUUID().toString(), ie.title().trim(), ie.description(), ie.period(),
                null, AggregateReference.to(u.getId()));
        return toDetails(facadeDbRest.saveEvent(event));
    }

    public List<EventDetails> getEventsByCreator(User u) {
        return facadeDbRest.findEventsByCreator(u.getId()).stream()
                .sorted(Comparator.comparing((Event e) -> e.getStatus() == EventStatus.CANCELED)
                        .thenComparing(e -> e.getPeriod().start()))
                .map((Event e) -> toDetails(e))
                .toList();
    }

    public List<EventDetails> getEventsByStatus(EventStatus status) {
        return facadeDbRest.findEventsByStatus(status).stream()
                .map((Event e) -> toDetails(e))
                .toList();
    }

    public EventDetails getEvent(User u, String eventId) {
        return toDetails(getOwnedEvent(u, eventId));
    }

    public EventDetails editEvent(User u, String eventId, EventInfo newInfoEvent) {
        Event event = getOwnedEvent(u, eventId);
        if (event.getStatus() == EventStatus.CANCELED) {
            throw new IllegalArgumentException("Não é possível editar um evento cancelado.");
        }
        if (event.getStatus() == EventStatus.ACTIVE) {
            ensureNotEnded(event, "Não é possível editar um evento que já passou.");
        }
        validate(newInfoEvent);

        LocalDateTime now = LocalDateTime.now();
        boolean startChanged = !newInfoEvent.period().start().equals(event.getPeriod().start());
        boolean endChanged = !newInfoEvent.period().end().equals(event.getPeriod().end());
        if (startChanged && newInfoEvent.period().start().isBefore(now)) {
            throw new IllegalArgumentException("O evento não pode ser remarcado para uma data que já passou.");
        }
        if (endChanged && !newInfoEvent.period().end().isAfter(now)) {
            throw new IllegalArgumentException("O fim do evento não pode estar no passado.");
        }
        checkDuplicate(u, eventId, newInfoEvent);

        event.setTitle(newInfoEvent.title().trim());
        event.setDescription(newInfoEvent.description());
        event.setPeriod(newInfoEvent.period());

        if (!startChanged && !endChanged) return toDetails(facadeDbRest.saveEvent(event));

        Allocation allocation = facadeDbRest.findAllocationById(event.getAllocationRef().getId())
                .orElseThrow(() -> new NoSuchElementException("Esse evento não possui alocação registrada."));
        AllocationInfo newAllocationInfo = new AllocationInfo(event.getId(), allocation.getVenueRef().getId(),
                event.getPeriod().start(), event.getPeriod().end());
        allocationService.updateAllocation(u, allocation, newAllocationInfo);

        return toDetails(facadeDbRest.saveEvent(event));
    }

    public EventDetails suspendEvent(User u, String eventId) {
        Event event = getOwnedEvent(u, eventId);
        if (event.getStatus() != EventStatus.ACTIVE) {
            throw new IllegalArgumentException("Apenas eventos ativos podem ser suspensos.");
        }
        ensureNotEnded(event, "Não é possível suspender um evento que já passou.");

        event.setStatus(EventStatus.SUSPENDED);

        if (event.getAllocationRef() == null) return toDetails(facadeDbRest.saveEvent(event));

        Allocation allocation = facadeDbRest.findAllocationById(event.getAllocationRef().getId())
                .orElseThrow(() -> new NoSuchElementException("Esse evento não possui alocação registrada."));
        allocation.setStatus(AllocationStatus.CANCELED);
        facadeDbRest.saveAllocation(allocation);

        event.setAllocationRef(null);

        return toDetails(facadeDbRest.saveEvent(event));
    }

    public EventDetails reactivateEvent(User u, String eventId) {
        Event event = getOwnedEvent(u, eventId);
        if (event.getStatus() != EventStatus.SUSPENDED) {
            throw new IllegalArgumentException("Apenas eventos suspensos podem ser reativados.");
        }
        ensureNotEnded(event, "A data deste evento já passou. Altere para uma data futura antes de reativar.");

        event.setStatus(EventStatus.NO_ALLOCATIONS);
        return toDetails(facadeDbRest.saveEvent(event));
    }

    public EventDetails cancelEvent(User u, String eventId) {
        Event event = getOwnedEvent(u, eventId);
        if (event.getStatus() == EventStatus.CANCELED) {
            throw new IllegalArgumentException("O evento já está cancelado.");
        }
        if (event.getStatus() == EventStatus.ACTIVE) {
            ensureNotEnded(event, "Não é possível cancelar um evento que já passou.");
        }

        event.setStatus(EventStatus.CANCELED);

        if (event.getAllocationRef() == null) return toDetails(facadeDbRest.saveEvent(event));

        Allocation allocation = facadeDbRest.findAllocationById(event.getAllocationRef().getId())
                .orElseThrow(() -> new NoSuchElementException("Esse evento não possui alocação registrada."));
        allocation.setStatus(AllocationStatus.CANCELED);
        facadeDbRest.saveAllocation(allocation);

        return toDetails(facadeDbRest.saveEvent(event));
    }

    public List<EventDetails> getEligibleEvents(User user) {
        ensureUser(user);
        return facadeDbRest.findEventsByCreator(user.getId()).stream()
                .filter(Event::isAllocatable)
                .map((Event e) -> toDetails(e))
                .toList();
    }

    private Event getOwnedEvent(User u, String eventId) {
        Event event = facadeDbRest.findEventById(eventId)
                .orElseThrow(() -> new NoSuchElementException("Evento não encontrado."));
        if (!event.isCreatedBy(u)) {
            throw new SecurityException("Apenas o organizador pode acessar este evento.");
        }
        return event;
    }

    public EventDetails toDetails(Event event) {
        User creator = facadeDbRest.findUserById(event.getCreatorRef().getId())
                .orElseThrow(() -> new NoSuchElementException("Organizador não encontrado."));

        Allocation allocation = null;
        Venue venue = null;
        User requester = null;

        if (event.getAllocationRef() != null) {
            allocation = facadeDbRest.findAllocationById(event.getAllocationRef().getId()).orElse(null);
            if (allocation != null) {
                venue = facadeDbRest.findVenueById(allocation.getVenueRef().getId()).orElse(null);
                requester = facadeDbRest.findUserById(allocation.getRequesterRef().getId()).orElse(null);
            }
        }
        return new EventDetails(event, creator, allocation, venue, requester);
    }

    private void ensureNotEnded(Event event, String message) {
        if (!event.getPeriod().end().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(message);
        }
    }

    private void validate(EventInfo ie) {
        if (ie == null) {
            throw new IllegalArgumentException("Os dados do evento não podem ser nulos.");
        }
        if (ie.title() == null || ie.title().isBlank()) {
            throw new IllegalArgumentException("O título do evento é obrigatório.");
        }
        if (ie.title().trim().length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("O título deve ter no máximo " + MAX_TITLE_LENGTH + " caracteres.");
        }
        if (ie.description() != null && ie.description().length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("A descrição deve ter no máximo " + MAX_DESCRIPTION_LENGTH + " caracteres.");
        }
        if (ie.period() == null) {
            throw new IllegalArgumentException("O período do evento é obrigatório.");
        }
    }

    private void checkDuplicate(User u, String ignoredEventId, EventInfo ie) {
        String title = ie.title().trim();
        facadeDbRest.findEventsByCreator(u.getId()).stream()
                .filter(e -> !e.getId().equals(ignoredEventId))
                .filter(e -> e.getStatus() != EventStatus.CANCELED)
                .filter(e -> e.getTitle().equalsIgnoreCase(title))
                .filter(e -> overlaps(e.getPeriod(), ie.period()))
                .findFirst()
                .ifPresent(e -> {
                    throw new DuplicateEventException(e);
                });
    }

    private boolean overlaps(Period a, Period b) {
        return a.start().isBefore(b.end()) && b.start().isBefore(a.end());
    }


    private void ensureUser(User user) {
        if (user == null) {
            throw new SecurityException("Usuário não autenticado.");
        }
    }
}
