package com.gradconnect.repository;

import com.gradconnect.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
    long countByActiveTrue();
    java.util.List<Job> findTop200ByActiveTrueOrderByCreatedAtDesc();
}