package alocaufsc.technicalservices.persistence;

import alocaufsc.domain.eventsystem.Registration;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends CrudRepository<Registration, String> {
    List<Registration> findByUserRef(String userId);
    Optional<Registration> findByEventRefAndUserRef(String eventId, String userId);
    long countByEventRef(String eventId);
}
