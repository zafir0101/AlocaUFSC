package alocaufsc.domain.eventsystem;

import alocaufsc.domain.MarkableAsOld;
import alocaufsc.domain.Period;
import alocaufsc.domain.allocationsystem.Allocation;
import alocaufsc.domain.entities.User;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Embedded;
import org.springframework.data.relational.core.mapping.Table;

@Table("events")
public class Event implements Persistable<String>, MarkableAsOld {
    @Transient
    private boolean isNew = true;

    @Id
    private String id;

    @Column("allocation_id")
    private AggregateReference<Allocation, String> allocationRef;

    @Column("creator_id")
    private AggregateReference<User, String> creatorRef;

    @Embedded.Nullable(prefix = "period_")
    private Period period;

    private String title;
    private String description;
    private EventStatus status;

    public Event() {}

    public Event(String id, String title, String description, Period period, AggregateReference<Allocation, String> allocationRef,
                 AggregateReference<User, String> creatorRef) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.period = period;
        this.status = EventStatus.NO_ALLOCATIONS;
        this.allocationRef = allocationRef;
        this.creatorRef = creatorRef;
    }

    public boolean isCreatedBy(User user) {
        return creatorRef != null && user != null && creatorRef.getId().equals(user.getId());
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @Override
    public void markAsOld() {
        isNew = false;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Period getPeriod() { return period; }
    public void setPeriod(Period period) { this.period = period; }
    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }
    public AggregateReference<Allocation, String> getAllocationRef() { return this.allocationRef; }
    public void setAllocationRef(AggregateReference<Allocation, String> allocation) { this.allocationRef = allocation; }
    public AggregateReference<User, String> getCreatorRef() { return creatorRef; }
    public void setCreatorRef(AggregateReference<User, String> creatorRef) { this.creatorRef = creatorRef; }
    public boolean isAllocatable() { return this.status == EventStatus.NO_ALLOCATIONS; }
}