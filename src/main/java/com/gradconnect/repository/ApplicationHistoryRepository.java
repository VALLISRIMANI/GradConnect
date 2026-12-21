package com.gradconnect.repository;

import com.gradconnect.entity.ApplicationHistory;
import com.gradconnect.entity.ApplicationStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApplicationHistoryRepository extends JpaRepository<ApplicationHistory, Long> {

    @Query("select h from ApplicationHistory h join fetch h.application a join fetch a.job " +
           "where a.user.id = :userId order by h.changedAt desc, h.id desc")
    List<ApplicationHistory> findRecentForUser(@Param("userId") Long userId, Pageable pageable);

    // How many of the user's applications EVER reached this status.
    @Query("select count(distinct h.application.id) from ApplicationHistory h " +
           "where h.application.user.id = :userId and h.toStatus = :status")
    long countApplicationsThatReached(@Param("userId") Long userId, @Param("status") ApplicationStatus status);
}