package com.gradconnect.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "resumes", indexes = @Index(name = "idx_resume_user", columnList = "user_id"))
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 255)
    private String fileName;

    @Column(nullable = false)
    private long fileSizeBytes;

    @Column(nullable = false)
    private int pageCount;

    // We keep the TEXT, not the PDF file (free cloud disks are temporary).
    @Column(nullable = false, columnDefinition = "longtext")
    private String extractedText;

    @Column(columnDefinition = "longtext")
    private String extractedDataJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(30)")
    private ResumeStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    protected Resume() { }

    public Resume(User user, String fileName, long fileSizeBytes, int pageCount, String extractedText) {
        this.user = user;
        this.fileName = fileName;
        this.fileSizeBytes = fileSizeBytes;
        this.pageCount = pageCount;
        this.extractedText = extractedText;
        this.status = ResumeStatus.TEXT_EXTRACTED;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public long getFileSizeBytes() { return fileSizeBytes; }
    public int getPageCount() { return pageCount; }
    public String getExtractedText() { return extractedText; }
    public String getExtractedDataJson() { return extractedDataJson; }
    public ResumeStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}