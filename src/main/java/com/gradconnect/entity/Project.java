package com.gradconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private UserProfile profile;

    @Column(nullable = false, length = 150) private String title;
    @Column(length = 2000) private String description;
    @Column(length = 300) private String techStack;
    @Column(length = 255) private String url;

    protected Project() { }

    public Project(UserProfile profile, String title, String description, String techStack, String url) {
        this.profile = profile;
        this.title = title;
        this.description = description;
        this.techStack = techStack;
        this.url = url;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getTechStack() { return techStack; }
    public String getUrl() { return url; }
}