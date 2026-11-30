package alocaufsc.entrypoint.DTO;

import java.time.LocalDateTime;

public record PublicationResponse(
        // Publicação
        String id,
        String title,
        String description,
        String photoUrl,
        LocalDateTime createdAt,
        // Evento
        String eventId,
        String eventTitle,
        String eventDescription,
        LocalDateTime start,
        LocalDateTime end,
        String venueName,
        String organizerId,
        String organizerName,
        long registrationCount,
        // Situação do usuário autenticado
        boolean registered,
        boolean mine
) {}
