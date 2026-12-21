package com.gradconnect.repository;

import com.gradconnect.entity.ApplicationStatus;
import com.gradconnect.entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    // @EntityGraph loads each application's job in the same query (avoids N+1).
    @EntityGraph(attributePaths = "job")
    Page<JobApplication> findByUserId(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = "job")
    Page<JobApplication> findByUserIdAndStatus(Long userId, ApplicationStatus status, Pageable pageable);

    // Id AND owner: a user can never load someone else's application.
    @EntityGraph(attributePaths = "job")
    Optional<JobApplication> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndJobId(Long userId, Long jobId);

    @Query("select a.status, count(a) from JobApplication a where a.user.id = :userId group by a.status")
    List<Object[]> countByStatusForUser(@Param("userId") Long userId);

    @Query("select a.status, count(a) from JobApplication a group by a.status")
    List<Object[]> countByStatusAll();
}