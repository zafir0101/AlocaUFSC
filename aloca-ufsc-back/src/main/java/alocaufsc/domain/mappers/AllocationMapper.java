package alocaufsc.domain.mappers;

import alocaufsc.domain.allocationsystem.Allocation;
import alocaufsc.domain.allocationsystem.AllocationInfo;
import alocaufsc.domain.allocationsystem.Venue;
import alocaufsc.domain.entities.User;
import alocaufsc.entrypoint.DTO.AllocationRequest;
import alocaufsc.entrypoint.DTO.AllocationResponse;
import alocaufsc.technicalservices.persistence.FacadeDbRest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;

@Component
public class AllocationMapper {
    private final FacadeDbRest facadeDbRest;

    AllocationMapper(FacadeDbRest facadeDbRest) { this.facadeDbRest = facadeDbRest; }

    public AllocationInfo toInfo(AllocationRequest request) {
        if (request == null) return null;
        return new AllocationInfo(request.eventId(), request.venueId(), request.start(), request.end());
    }

    public AllocationResponse toResponse(Allocation a) {
        User requester = facadeDbRest.findUserById(a.getRequesterRef().getId())
                .orElseThrow(() -> new NoSuchElementException("Requisitante inválido."));
        Venue venue = facadeDbRest.findVenueById(a.getVenueRef().getId())
                .orElseThrow(() -> new NoSuchElementException("Espaço Físico inválido."));

        return new AllocationResponse(
                a.getId(), a.getStatus(),
                a.getVenueRef().getId(), requester.getFullName(), venue.getLocation(),
                requester.getId(), requester.getFullName(),
                a.getStart(), a.getEndTime(),
                a.getCreatedAt(), a.getReviewedAt(), a.getRejectionReason());
    }

    public List<AllocationResponse> toResponseList(List<Allocation> allocations) {
        return allocations.stream().map(this::toResponse).toList();
    }
}
