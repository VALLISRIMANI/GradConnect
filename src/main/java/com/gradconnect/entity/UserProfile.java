package com.gradconnect.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 150)  private String headline;
    @Column(length = 2000) private String summary;
    @Column(length = 100)  private String location;
    @Column(length = 100)  private String targetRole;
    @Column(length = 255)  private String linkedinUrl;
    @Column(length = 255)  private String githubUrl;
    @Column(length = 500)  private String careerInterests;
    private LocalDateTime updatedAt;

    // cascade = ALL: saving the profile saves its children.
    // orphanRemoval = true: a child removed from the list is deleted from the database.
    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Education> educations = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Project> projects = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Certification> certifications = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "user_skills",
            joinColumns = @JoinColumn(name = "profile_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private Set<Skill> skills = new HashSet<>();

    protected UserProfile() { }

    public UserProfile(User user) {
        this.user = user;
        touch();
    }

    public void updateBasics(String headline, String summary, String location, String targetRole,
                             String linkedinUrl, String githubUrl, String careerInterests) {
        this.headline = headline;
        this.summary = summary;
        this.location = location;
        this.targetRole = targetRole;
        this.linkedinUrl = linkedinUrl;
        this.githubUrl = githubUrl;
        this.careerInterests = careerInterests;
        touch();
    }

    public void replaceEducations(List<Education> newOnes) {
        educations.clear();
        educations.addAll(newOnes);
        touch();
    }

    public void replaceProjects(List<Project> newOnes) {
        projects.clear();
        projects.addAll(newOnes);
        touch();
    }

    public void replaceCertifications(List<Certification> newOnes) {
        certifications.clear();
        certifications.addAll(newOnes);
        touch();
    }

    public void replaceSkills(Set<Skill> newSkills) {
        skills.clear();
        skills.addAll(newSkills);
        touch();
    }

    private void touch() { this.updatedAt = LocalDateTime.now(); }

    public User getUser() { return user; }
    public String getHeadline() { return headline; }
    public String getSummary() { return summary; }
    public String getLocation() { return location; }
    public String getTargetRole() { return targetRole; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public String getGithubUrl() { return githubUrl; }
    public String getCareerInterests() { return careerInterests; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<Education> getEducations() { return educations; }
    public List<Project> getProjects() { return projects; }
    public List<Certification> getCertifications() { return certifications; }
    public Set<Skill> getSkills() { return skills; }
}