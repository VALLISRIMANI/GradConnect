package com.gradconnect.repository;

import com.gradconnect.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByNormalizedNameIn(Collection<String> normalizedNames);
    List<Skill> findTop20ByNameContainingIgnoreCaseOrderByNameAsc(String text);
}