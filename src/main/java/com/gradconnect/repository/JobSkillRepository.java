package com.gradconnect.repository;

import com.gradconnect.entity.JobSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface JobSkillRepository extends JpaRepository<JobSkill, Long> {

    // ONE query for many jobs, with each skill loaded in the same query (join fetch).
    @Query("select js from JobSkill js join fetch js.skill where js.job.id in :jobIds")
    List<JobSkill> fetchByJobIds(@Param("jobIds") Collection<Long> jobIds);
}