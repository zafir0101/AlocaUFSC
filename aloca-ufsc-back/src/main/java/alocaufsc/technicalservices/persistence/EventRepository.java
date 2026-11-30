package alocaufsc.technicalservices.persistence;

import alocaufsc.domain.eventsystem.Event;
import alocaufsc.domain.eventsystem.EventStatus;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends CrudRepository<Event, String> {
    Optional<Event> findByAllocationRef(String allocationRef);
    List<Event> findByCreatorRef(String creatorId);
    List<Event> findByStatus(EventStatus status);
}
