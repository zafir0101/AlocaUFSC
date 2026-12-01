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
import java.util.Optional;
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

        // Salva antes: o listener de alocação recarrega o evento do banco e altera o status.
        facadeDbRest.saveEvent(event);

        boolean hasLiveAllocation = event.getAllocationRef() != null
                && (event.getStatus() == EventStatus.ACTIVE || event.getStatus() == EventStatus.PENDING);

        if ((startChanged || endChanged) && hasLiveAllocation) {
            Allocation allocation = facadeDbRest.findAllocationById(event.getAllocationRef().getId())
                    .orElseThrow(() -> new NoSuchElementException("Esse evento não possui alocação registrada."));
            AllocationInfo newAllocationInfo = new AllocationInfo(event.getId(), allocation.getVenueRef().getId(),
                    event.getPeriod().start(), event.getPeriod().end());
            allocationService.updateAllocation(u, allocation, newAllocationInfo);
        }

        // Recarrega: o status pode ter sido alterado pelo listener (PENDING ou NO_ALLOCATIONS).
        return toDetails(facadeDbRest.findEventById(eventId)
                .orElseThrow(() -> new NoSuchElementException("Evento não encontrado.")));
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

    // ------------------------------------------------------------------
    // Inscrições
    // ------------------------------------------------------------------

    public synchronized RegistrationDetails register(User u, String eventId) {
        ensureUser(u);
        Event event = facadeDbRest.findEventById(eventId)
                .orElseThrow(() -> new NoSuchElementException("Evento não encontrado."));
        if (event.isCreatedBy(u)) {
            throw new IllegalArgumentException("O organizador não pode se inscrever no próprio evento.");
        }
        if (event.getStatus() != EventStatus.ACTIVE) {
            throw new IllegalStateException("Este evento não está aberto para inscrições.");
        }
        ensureNotEnded(event, "Não é possível se inscrever em um evento que já terminou.");
        if (facadeDbRest.findRegistration(eventId, u.getId()).isPresent()) {
            throw new IllegalStateException("Você já está inscrito neste evento.");
        }

        Registration registration = new Registration(UUID.randomUUID().toString(), AggregateReference.to(eventId),
                AggregateReference.to(u.getId()), LocalDateTime.now());
        facadeDbRest.saveRegistration(registration);
        return new RegistrationDetails(registration, toDetails(event));
    }

    public synchronized void unregister(User u, String eventId) {
        ensureUser(u);
        Registration registration = facadeDbRest.findRegistration(eventId, u.getId())
                .orElseThrow(() -> new NoSuchElementException("Você não está inscrito neste evento."));
        if (!registration.belongsTo(u)) {
            throw new SecurityException("Você só pode remover a sua própria inscrição.");
        }
        facadeDbRest.deleteRegistration(registration.getId());
    }

    public List<RegistrationDetails> getMyRegistrations(User u) {
        ensureUser(u);
        return facadeDbRest.findRegistrationsByUser(u.getId()).stream()
                .map(r -> facadeDbRest.findEventById(r.getEventRef().getId())
                        .map(e -> new RegistrationDetails(r, toDetails(e))))
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing((RegistrationDetails d) -> d.event().event().getPeriod().start()))
                .toList();
    }

    public boolean isRegistered(User u, String eventId) {
        return u != null && facadeDbRest.findRegistration(eventId, u.getId()).isPresent();
    }

    public long countRegistrations(String eventId) {
        return facadeDbRest.countRegistrationsByEvent(eventId);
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