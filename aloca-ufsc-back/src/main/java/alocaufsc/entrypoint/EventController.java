package alocaufsc.entrypoint;

import alocaufsc.domain.Period;
import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.*;
import alocaufsc.domain.mappers.RegistrationMapper;
import alocaufsc.entrypoint.DTO.EventRequest;
import alocaufsc.entrypoint.DTO.EventResponse;
import alocaufsc.entrypoint.DTO.RegistrationResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
public class EventController {

    private final EventService eventService;
    private final RegistrationMapper registrationMapper;

    public EventController(EventService eventService, RegistrationMapper registrationMapper) {
        this.eventService = eventService;
        this.registrationMapper = registrationMapper;
    }

    @GetMapping("/me")
    public List<EventResponse> getMyEvents(@AuthenticationPrincipal User user) {
        return eventService.getEventsByCreator(user).stream()
                .map(eventDetails -> EventResponse.from(eventDetails))
                .toList();
    }

    @GetMapping("/{id}")
    public EventResponse getEvent(@AuthenticationPrincipal User user, @PathVariable String id) {
        EventDetails eventDetails = eventService.getEvent(user, id);
        return EventResponse.from(eventDetails);
    }

    @GetMapping("/status/{status}")
    public List<EventResponse> getEventsByStatus(@PathVariable EventStatus status) {
        return eventService.getEventsByStatus(status).stream()
                .map(event -> EventResponse.from(event))
                .toList();
    }

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@AuthenticationPrincipal User user, @RequestBody EventRequest request) {
        EventDetails eventDetails = eventService.createEvent(user, toInfoEvent(request));
        EventResponse response = EventResponse.from(eventDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public EventResponse editEvent(@AuthenticationPrincipal User user, @PathVariable String id, @RequestBody EventRequest request) {
        EventDetails eventDetails = eventService.editEvent(user, id, toInfoEvent(request));
        return EventResponse.from(eventDetails);
    }

    @PatchMapping("/{id}/cancel")
    public EventResponse cancelEvent(@AuthenticationPrincipal User user, @PathVariable String id) {
        EventDetails eventDetails = eventService.cancelEvent(user, id);
        return EventResponse.from(eventDetails);
    }

    @PatchMapping("/{id}/suspend")
    public EventResponse suspendEvent(@AuthenticationPrincipal User user, @PathVariable String id) {
        EventDetails eventDetails = eventService.suspendEvent(user, id);
        return EventResponse.from(eventDetails);
    }

    @PatchMapping("/{id}/reactivate")
    public EventResponse reactivateEvent(@AuthenticationPrincipal User user, @PathVariable String id) {
        EventDetails eventDetails = eventService.reactivateEvent(user, id);
        return EventResponse.from(eventDetails);
    }

    @GetMapping("/eligible-events")
    public List<EventResponse> eligibleEvents(@AuthenticationPrincipal User user) {
        return (eventService.getEligibleEvents(user).stream().map(EventResponse::from).toList());
    }

    // ------------------------------------------------------------ Inscrições

    @GetMapping("/registrations")
    public List<RegistrationResponse> myRegistrations(@AuthenticationPrincipal User user) {
        return registrationMapper.toResponseList(eventService.getMyRegistrations(user));
    }

    @PostMapping("/{id}/registration")
    public ResponseEntity<RegistrationResponse> register(@AuthenticationPrincipal User user, @PathVariable String id) {
        RegistrationResponse response = registrationMapper.toResponse(eventService.register(user, id));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}/registration")
    public ResponseEntity<Void> unregister(@AuthenticationPrincipal User user, @PathVariable String id) {
        eventService.unregister(user, id);
        return ResponseEntity.noContent().build();
    }

    private EventInfo toInfoEvent(EventRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Os dados do evento não podem ser nulos.");
        }
        return new EventInfo(request.title(), request.description(), new Period(request.start(), request.end()), null);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleStatus(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("mensagem", e.getReason()));
    }

    @ExceptionHandler(DuplicateEventException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(DuplicateEventException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("mensagem", e.getMessage(), "eventoId", e.getExistingEvent().getId()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("mensagem", e.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NoSuchElementException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensagem", e.getMessage()));
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, String>> handleForbidden(SecurityException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("mensagem", e.getMessage()));
    }
}