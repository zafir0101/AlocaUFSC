package alocaufsc.technicalservices.persistence;

import alocaufsc.domain.socialsystem.Publication;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PublicationRepository extends CrudRepository<Publication, String> {
    Optional<Publication> findByEventRef(String eventId);
}
