package alocaufsc.technicalservices.persistence;

import alocaufsc.domain.allocationsystem.Allocation;
import alocaufsc.domain.allocationsystem.AllocationStatus;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface AllocationRepository extends CrudRepository<Allocation, String> {
    List<Allocation> findByStatus(AllocationStatus status);
    List<Allocation> findByRequesterRef(String requesterId);
}
