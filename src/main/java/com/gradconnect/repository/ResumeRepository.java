package com.gradconnect.repository;

import com.gradconnect.entity.Resume;
import com.gradconnect.entity.ResumeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

    List<Resume> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Id AND owner, as always: nobody can load another user's resume.
    Optional<Resume> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    // Small, separate update queries, so we never keep a transaction open during the AI call.
    @Modifying
    @Transactional
    @Query("update Resume r set r.extractedDataJson = :json, r.status = :status, r.updatedAt = :now where r.id = :id")
    int updateExtraction(@Param("id") Long id, @Param("json") String json,
                         @Param("status") ResumeStatus status, @Param("now") LocalDateTime now);

    // Only marks failure if there is no earlier successful data to protect.
    @Modifying
    @Transactional
    @Query("update Resume r set r.status = :status, r.updatedAt = :now where r.id = :id and r.extractedDataJson is null")
    int markFailed(@Param("id") Long id, @Param("status") ResumeStatus status, @Param("now") LocalDateTime now);
}