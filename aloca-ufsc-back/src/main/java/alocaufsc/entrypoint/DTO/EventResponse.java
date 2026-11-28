package alocaufsc.entrypoint.DTO;

import alocaufsc.domain.allocationsystem.Allocation;
import alocaufsc.domain.allocationsystem.AllocationStatus;
import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import alocaufsc.domain.eventsystem.EventDetails;
import alocaufsc.technicalservices.persistence.FacadeDbRest;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

public record EventResponse(
        // Event Information
        String id,
        String title,
        String description,
        LocalDateTime start,
        LocalDateTime end,
        String creatorName,
        String status,
        // Allocation Information
        String allocationId,
        String venueName,
        String requesterName
) {
    public static EventResponse from(EventDetails d) {
        Event e = d.event();
        Allocation a = d.allocation();
        return new EventResponse(
                e.getId(), e.getTitle(), e.getDescription(),
                e.getPeriod().start(), e.getPeriod().end(),
                d.creator().getFullName(),
                e.getStatus().name(),
                a != null ? a.getId() : null,
                d.hasVenue() ? d.venue().getName() : null,
                d.requester() != null ? d.requester().getFullName() : null
        );
    }
}
