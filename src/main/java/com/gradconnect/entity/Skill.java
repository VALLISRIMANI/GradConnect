package com.gradconnect.entity;

import com.gradconnect.util.SkillNormalizer;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "skills")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;                 // display name, e.g. "Spring Boot"

    @Column(nullable = false, unique = true, length = 60)
    private String normalizedName;       // e.g. "springboot"

    protected Skill() { }

    public Skill(String name) {
        this.name = name;
        this.normalizedName = SkillNormalizer.normalize(name);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getNormalizedName() { return normalizedName; }

    // Two skills are "the same" if their normalized names match.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Skill other)) return false;
        return Objects.equals(normalizedName, other.normalizedName);
    }

    @Override
    public int hashCode() { return Objects.hash(normalizedName); }
}