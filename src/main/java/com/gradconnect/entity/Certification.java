package com.gradconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "certifications")
public class Certification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private UserProfile profile;

    @Column(nullable = false, length = 150) private String name;
    @Column(length = 100) private String issuer;
    private Integer issueYear;

    protected Certification() { }

    public Certification(UserProfile profile, String name, String issuer, Integer issueYear) {
        this.profile = profile;
        this.name = name;
        this.issuer = issuer;
        this.issueYear = issueYear;
    }

    public String getName() { return name; }
    public String getIssuer() { return issuer; }
    public Integer getIssueYear() { return issueYear; }
}