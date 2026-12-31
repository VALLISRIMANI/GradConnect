package com.gradconnect.repository;

import com.gradconnect.entity.ResumeAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {

    List<ResumeAnalysis> findTop10ByResumeIdOrderByCreatedAtDescIdDesc(Long resumeId);

    void deleteByResumeId(Long resumeId);
}