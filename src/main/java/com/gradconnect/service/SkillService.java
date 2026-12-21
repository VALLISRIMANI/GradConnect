package com.gradconnect.service;

import com.gradconnect.entity.Skill;
import com.gradconnect.repository.SkillRepository;
import com.gradconnect.util.SkillNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /** Find-or-create: returns one Skill per distinct normalized name. */
    @Transactional
    public Set<Skill> findOrCreate(Collection<String> rawNames) {
        Map<String, String> wanted = new LinkedHashMap<>();   // normalized -> display name
        if (rawNames != null) {
            for (String raw : rawNames) {
                if (raw == null) continue;
                String display = raw.trim().replaceAll("\\s+", " ");
                String normalized = SkillNormalizer.normalize(display);
                if (!normalized.isEmpty()) wanted.putIfAbsent(normalized, display);
            }
        }
        if (wanted.isEmpty()) return new LinkedHashSet<>();

        Map<String, Skill> existing = skillRepository.findByNormalizedNameIn(wanted.keySet()).stream()
                .collect(Collectors.toMap(Skill::getNormalizedName, s -> s));

        Set<Skill> result = new LinkedHashSet<>();
        wanted.forEach((normalized, display) ->
                result.add(existing.computeIfAbsent(normalized,
                        k -> skillRepository.save(new Skill(display)))));
        return result;
    }
}