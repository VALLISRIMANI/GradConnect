package com.gradconnect.service;

import com.gradconnect.dto.*;
import com.gradconnect.entity.*;
import com.gradconnect.exception.BadRequestException;
import com.gradconnect.exception.ResourceNotFoundException;
import com.gradconnect.repository.SkillRepository;
import com.gradconnect.repository.UserProfileRepository;
import com.gradconnect.repository.UserRepository;
import com.gradconnect.util.SkillNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final SkillRepository skillRepository;

    public ProfileService(UserRepository userRepository,
                          UserProfileRepository profileRepository,
                          SkillRepository skillRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.skillRepository = skillRepository;
    }

    // @Transactional keeps the database session open, so lazy collections
    // (educations, skills...) can be read safely while we build the response.

    @Transactional
    public ProfileResponse getProfile(String email) {
        return toResponse(loadOrCreate(email));
    }

    @Transactional
    public ProfileResponse updateBasics(String email, ProfileUpdateRequest r) {
        UserProfile profile = loadOrCreate(email);
        profile.updateBasics(clean(r.headline()), clean(r.summary()), clean(r.location()),
                clean(r.targetRole()), clean(r.linkedinUrl()), clean(r.githubUrl()),
                clean(r.careerInterests()));
        return toResponse(profile);
    }

    @Transactional
    public ProfileResponse replaceEducations(String email, List<EducationDto> dtos) {
        for (EducationDto d : dtos) {
            if (d.startYear() != null && d.endYear() != null && d.endYear() < d.startYear()) {
                throw new BadRequestException("End year cannot be before start year for " + d.institution());
            }
        }
        UserProfile profile = loadOrCreate(email);
        List<Education> list = dtos.stream()
                .map(d -> new Education(profile, d.institution().trim(), d.degree().trim(),
                        clean(d.fieldOfStudy()), d.startYear(), d.endYear(), clean(d.grade())))
                .toList();
        profile.replaceEducations(list);
        return toResponse(profile);
    }

    @Transactional
    public ProfileResponse replaceProjects(String email, List<ProjectDto> dtos) {
        UserProfile profile = loadOrCreate(email);
        List<Project> list = dtos.stream()
                .map(d -> new Project(profile, d.title().trim(), clean(d.description()),
                        clean(d.techStack()), clean(d.url())))
                .toList();
        profile.replaceProjects(list);
        return toResponse(profile);
    }

    @Transactional
    public ProfileResponse replaceCertifications(String email, List<CertificationDto> dtos) {
        UserProfile profile = loadOrCreate(email);
        List<Certification> list = dtos.stream()
                .map(d -> new Certification(profile, d.name().trim(), clean(d.issuer()), d.issueYear()))
                .toList();
        profile.replaceCertifications(list);
        return toResponse(profile);
    }

    /** Find-or-create each skill by its normalized name, then replace the user's skill set. */
    @Transactional
    public ProfileResponse replaceSkills(String email, List<String> rawSkills) {
        // normalizedName -> display name. Duplicates ("java", "JAVA") collapse into one entry.
        Map<String, String> wanted = new LinkedHashMap<>();
        for (String raw : rawSkills) {
            String display = raw.trim().replaceAll("\\s+", " ");
            String normalized = SkillNormalizer.normalize(display);
            if (!normalized.isEmpty()) {
                wanted.putIfAbsent(normalized, display);
            }
        }

        UserProfile profile = loadOrCreate(email);

        Map<String, Skill> existing = skillRepository.findByNormalizedNameIn(wanted.keySet()).stream()
                .collect(Collectors.toMap(Skill::getNormalizedName, s -> s));

        Set<Skill> result = new HashSet<>();
        for (Map.Entry<String, String> entry : wanted.entrySet()) {
            Skill skill = existing.get(entry.getKey());
            if (skill == null) {
                skill = skillRepository.save(new Skill(entry.getValue()));   // new skill joins the master list
            }
            result.add(skill);
        }
        profile.replaceSkills(result);
        return toResponse(profile);
    }

    // ---------- helpers ----------

    private UserProfile loadOrCreate(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return profileRepository.findByUserId(user.getId())
                .orElseGet(() -> profileRepository.save(new UserProfile(user)));
    }

    /** Trim; turn blank into null so we don't store empty strings. */
    private static String clean(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private ProfileResponse toResponse(UserProfile p) {
        User u = p.getUser();
        return new ProfileResponse(
                u.getFullName(), u.getEmail(),
                p.getHeadline(), p.getSummary(), p.getLocation(), p.getTargetRole(),
                p.getLinkedinUrl(), p.getGithubUrl(), p.getCareerInterests(),
                p.getEducations().stream()
                        .map(e -> new EducationDto(e.getInstitution(), e.getDegree(), e.getFieldOfStudy(),
                                e.getStartYear(), e.getEndYear(), e.getGrade()))
                        .toList(),
                p.getProjects().stream()
                        .map(x -> new ProjectDto(x.getTitle(), x.getDescription(), x.getTechStack(), x.getUrl()))
                        .toList(),
                p.getCertifications().stream()
                        .map(c -> new CertificationDto(c.getName(), c.getIssuer(), c.getIssueYear()))
                        .toList(),
                p.getSkills().stream().map(Skill::getName)
                        .sorted(String.CASE_INSENSITIVE_ORDER).toList(),
                p.getUpdatedAt());
    }
}