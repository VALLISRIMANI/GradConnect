package com.gradconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "job_skills",
        uniqueConstraints = @UniqueConstraint(columnNames = {"job_id", "skill_id"}))
public class JobSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(name = "is_required", nullable = false)
    private boolean required;

    protected JobSkill() { }

    public JobSkill(Job job, Skill skill, boolean required) {
        this.job = job;
        this.skill = skill;
        this.required = required;
    }

    public Job getJob() { return job; }
    public Skill getSkill() { return skill; }
    public boolean isRequired() { return required; }
    public void setRequired(boolean required) { this.required = required; }
}