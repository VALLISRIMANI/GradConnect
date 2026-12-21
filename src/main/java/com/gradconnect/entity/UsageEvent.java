package com.gradconnect.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "usage_events", indexes = {
        @Index(name = "idx_usage_created", columnList = "created_at"),
        @Index(name = "idx_usage_user_type", columnList = "user_id, event_type")
})
public class UsageEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Plain id, not a foreign key: analytics rows must never block or break user actions.
    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(40)")
    private UsageEventType eventType;

    private Long referenceId;      // e.g. the job id or application id

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected UsageEvent() { }

    public UsageEvent(Long userId, UsageEventType eventType, Long referenceId) {
        this.userId = userId;
        this.eventType = eventType;
        this.referenceId = referenceId;
        this.createdAt = LocalDateTime.now();
    }

    public Long getUserId() { return userId; }
    public UsageEventType getEventType() { return eventType; }
    public Long getReferenceId() { return referenceId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}