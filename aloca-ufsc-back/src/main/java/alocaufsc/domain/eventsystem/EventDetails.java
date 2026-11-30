package alocaufsc.domain.eventsystem;

import alocaufsc.domain.allocationsystem.Allocation;
import alocaufsc.domain.allocationsystem.AllocationStatus;
import alocaufsc.domain.allocationsystem.Venue;
import alocaufsc.domain.entities.User;

public record EventDetails(Event event, User creator, Allocation allocation, Venue venue, User requester) {
    public boolean hasVenue() {
        return allocation != null && venue != null
                && allocation.getStatus() != AllocationStatus.REJECTED;
    }
}
