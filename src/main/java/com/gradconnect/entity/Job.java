package com.gradconnect.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150) private String title;
    @Column(nullable = false, length = 150) private String company;
    @Column(length = 100) private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobType jobType;

    @Column(nullable = false)
    private Integer minExperienceYears = 0;

    @Column(nullable = false, length = 5000) private String description;
    @Column(length = 1000) private String eligibility;
    @Column(length = 255) private String applyUrl;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JobSkill> jobSkills = new ArrayList<>();

    protected Job() { }

    public Job(String title, String company, String location, JobType jobType,
               Integer minExperienceYears, String description, String eligibility, String applyUrl) {
        updateDetails(title, company, location, jobType, minExperienceYears,
                description, eligibility, applyUrl);
    }

    public void updateDetails(String title, String company, String location, JobType jobType,
                              Integer minExperienceYears, String description,
                              String eligibility, String applyUrl) {
        this.title = title;
        this.company = company;
        this.location = location;
        this.jobType = jobType;
        this.minExperienceYears = minExperienceYears == null ? 0 : minExperienceYears;
        this.description = description;
        this.eligibility = eligibility;
        this.applyUrl = applyUrl;
    }

    /**
     * Makes the job's skills equal to 'wanted' (skill -> isRequired).
     * We update the existing rows (remove / change / add) instead of "clear and re-add",
     * because Hibernate runs INSERTs before DELETEs when flushing. Re-adding the same
     * skill would hit the unique (job_id, skill_id) constraint.
     */
    public void replaceSkills(Map<Skill, Boolean> wanted) {
        jobSkills.removeIf(js -> !wanted.containsKey(js.getSkill()));

        Set<Skill> already = new HashSet<>();
        for (JobSkill js : jobSkills) {
            js.setRequired(wanted.get(js.getSkill()));
            already.add(js.getSkill());
        }
        wanted.forEach((skill, required) -> {
            if (!already.contains(skill)) {
                jobSkills.add(new JobSkill(this, skill, required));
            }
        });
    }

    public void deactivate() { this.active = false; }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    void onUpdate() { this.updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getCompany() { return company; }
    public String getLocation() { return location; }
    public JobType getJobType() { return jobType; }
    public Integer getMinExperienceYears() { return minExperienceYears; }
    public String getDescription() { return description; }
    public String getEligibility() { return eligibility; }
    public String getApplyUrl() { return applyUrl; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<JobSkill> getJobSkills() { return jobSkills; }
}