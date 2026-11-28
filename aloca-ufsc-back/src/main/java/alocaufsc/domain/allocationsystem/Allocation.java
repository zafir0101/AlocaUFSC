package alocaufsc.domain.allocationsystem;

import alocaufsc.domain.MarkableAsOld;
import alocaufsc.domain.Period;
import alocaufsc.domain.entities.User;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("allocations")
public class Allocation implements Persistable<String>, MarkableAsOld {
    @Transient
    private boolean isNew = true;

    @Id
    private String id;

    @Column("venue_id")
    private AggregateReference<Venue, String> venueRef;

    @Column("requester_id")
    private AggregateReference<User, String> requesterRef;

    @Column("reviewer_id")
    private AggregateReference<User, String> reviewerRef;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private AllocationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
    private String rejectionReason;

    public Allocation() {}

    public Allocation(String id, AggregateReference<Venue, String> venueRef, AggregateReference<User, String> requesterRef,
                      LocalDateTime startTime, LocalDateTime endTime, LocalDateTime createdAt) {
        this.id = id;
        this.venueRef = venueRef;
        this.requesterRef = requesterRef;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = AllocationStatus.PENDING;
        this.createdAt = createdAt;
    }

    public void updateData(AggregateReference<Venue, String> venueId, LocalDateTime start, LocalDateTime end) {
        this.venueRef = venueId;
        this.startTime = start;
        this.endTime = end;
    }

    public boolean overlaps(LocalDateTime otherStart, LocalDateTime otherEnd) {
        return startTime.isBefore(otherEnd) && otherStart.isBefore(endTime);
    }

    public Period getPeriod() { return new Period(startTime, endTime); }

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
    public AggregateReference<Venue, String> getVenueRef() { return venueRef; }
    public AggregateReference<User, String> getRequesterRef() { return requesterRef; }
    public LocalDateTime getStart() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public AllocationStatus getStatus() { return status; }
    public void setStatus(AllocationStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public AggregateReference<User, String> getReviewerRef() { return reviewerRef; }
    public void setReviewerRef(AggregateReference<User, String> reviewerRef) { this.reviewerRef = reviewerRef; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}