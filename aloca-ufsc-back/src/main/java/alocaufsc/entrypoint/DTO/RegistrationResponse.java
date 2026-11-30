package alocaufsc.entrypoint.DTO;

import java.time.LocalDateTime;

public record RegistrationResponse(String id, String eventId, LocalDateTime registeredAt, String organizerId,
                                   EventResponse event) {}
