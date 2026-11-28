package alocaufsc.technicalservices.persistence;

import alocaufsc.domain.allocationsystem.Venue;
import org.springframework.cglib.core.Local;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VenueRepository extends CrudRepository<Venue, String> {
    @Query("""
            SELECT *
            FROM venues v
            WHERE NOT EXISTS (
                SELECT 1
                FROM allocations a
                WHERE a.venue_id = v.id
                    AND a.status = 'APPROVED'
                    AND a.start_time < :end
                    AND a.end_time > :start
            )
           """)
    List<Venue> findAvailableVenues(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
            SELECT COUNT(id)
            FROM allocations a
            WHERE a.venue_id = :id
                AND a.status = 'APPROVED'
                AND a.start_time < :end
                AND a.end_time > :start
            """)
    long hasConflict(
            @Param("id") String id,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}