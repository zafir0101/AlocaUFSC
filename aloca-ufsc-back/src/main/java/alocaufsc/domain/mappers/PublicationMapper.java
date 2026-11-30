package alocaufsc.domain.mappers;

import alocaufsc.domain.eventsystem.Event;
import alocaufsc.domain.eventsystem.EventDetails;
import alocaufsc.domain.socialsystem.Publication;
import alocaufsc.domain.socialsystem.PublicationDetails;
import alocaufsc.domain.socialsystem.PublicationInfo;
import alocaufsc.entrypoint.DTO.PublicationRequest;
import alocaufsc.entrypoint.DTO.PublicationResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PublicationMapper {

    public PublicationInfo toInfo(PublicationRequest request) {
        if (request == null) return null;
        return new PublicationInfo(request.eventId(), request.title(), request.description(), request.photoUrl());
    }

    public PublicationResponse toResponse(PublicationDetails d) {
        Publication p = d.publication();
        EventDetails ed = d.event();
        Event e = ed.event();

        return new PublicationResponse(
                p.getId(), p.getTitle(), p.getDescription(), p.getPhotoUrl(), p.getCreatedAt(),
                e.getId(), e.getTitle(), e.getDescription(),
                e.getPeriod().start(), e.getPeriod().end(),
                ed.hasVenue() ? ed.venue().getName() : null,
                ed.creator().getId(), ed.creator().getFullName(),
                d.registrationCount(),
                d.registered(), d.viewerIsOrganizer());
    }

    public List<PublicationResponse> toResponseList(List<PublicationDetails> publications) {
        return publications.stream().map(this::toResponse).toList();
    }
}
