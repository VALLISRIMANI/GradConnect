package com.gradconnect.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "applications",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "job_id"}),
        indexes = @Index(name = "idx_app_user_status", columnList = "user_id, status"))
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(30)")
    private ApplicationStatus status;

    @Column(length = 2000)
    private String notes;

    private LocalDateTime appliedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("changedAt ASC, id ASC")
    private List<ApplicationHistory> history = new ArrayList<>();

    protected JobApplication() { }

    public JobApplication(User user, Job job, ApplicationStatus initialStatus, String notes) {
        this.user = user;
        this.job = job;
        this.status = initialStatus;
        this.notes = notes;
        if (initialStatus == ApplicationStatus.APPLIED) {
            this.appliedAt = LocalDateTime.now();
        }
        this.history.add(new ApplicationHistory(this, null, initialStatus, "Application created"));
    }

    /** Validation of the move happens in the service. This method just applies it and records history. */
    public void changeStatus(ApplicationStatus next, String note) {
        ApplicationStatus previous = this.status;
        this.status = next;
        if (next == ApplicationStatus.APPLIED && appliedAt == null) {
            this.appliedAt = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
        this.history.add(new ApplicationHistory(this, previous, next, note));
    }

    public void updateNotes(String notes) {
        this.notes = notes;
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Job getJob() { return job; }
    public ApplicationStatus getStatus() { return status; }
    public String getNotes() { return notes; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<ApplicationHistory> getHistory() { return history; }
}