package com.gradconnect.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "resume_analyses",
        indexes = @Index(name = "idx_analysis_resume", columnList = "resume_id, created_at"))
public class ResumeAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @Column(length = 100)
    private String targetRole;

    @Column(nullable = false, columnDefinition = "longtext")
    private String resultJson;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected ResumeAnalysis() { }

    public ResumeAnalysis(Resume resume, String targetRole, String resultJson) {
        this.resume = resume;
        this.targetRole = targetRole;
        this.resultJson = resultJson;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getTargetRole() { return targetRole; }
    public String getResultJson() { return resultJson; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}