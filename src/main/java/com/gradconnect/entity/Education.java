package com.gradconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "educations")
public class Education {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private UserProfile profile;

    @Column(nullable = false, length = 150) private String institution;
    @Column(nullable = false, length = 100) private String degree;
    @Column(length = 100) private String fieldOfStudy;
    private Integer startYear;
    private Integer endYear;
    @Column(length = 50) private String grade;

    protected Education() { }

    public Education(UserProfile profile, String institution, String degree, String fieldOfStudy,
                     Integer startYear, Integer endYear, String grade) {
        this.profile = profile;
        this.institution = institution;
        this.degree = degree;
        this.fieldOfStudy = fieldOfStudy;
        this.startYear = startYear;
        this.endYear = endYear;
        this.grade = grade;
    }

    public String getInstitution() { return institution; }
    public String getDegree() { return degree; }
    public String getFieldOfStudy() { return fieldOfStudy; }
    public Integer getStartYear() { return startYear; }
    public Integer getEndYear() { return endYear; }
    public String getGrade() { return grade; }
}