package com.gradconnect.service;

import com.gradconnect.dto.*;
import com.gradconnect.entity.*;
import com.gradconnect.exception.ResourceNotFoundException;
import com.gradconnect.mapper.JobMapper;
import com.gradconnect.repository.*;
import com.gradconnect.util.SkillNormalizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final JobSkillRepository jobSkillRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final MatchService matchService;
    private final UsageTrackingService usageTrackingService;

    public JobService(JobRepository jobRepository,
                      JobSkillRepository jobSkillRepository,
                      UserRepository userRepository,
                      UserProfileRepository profileRepository,
                      MatchService matchService,
                      UsageTrackingService usageTrackingService) {
        this.jobRepository = jobRepository;
        this.jobSkillRepository = jobSkillRepository;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.matchService = matchService;
        this.usageTrackingService = usageTrackingService;
    }

    @Transactional(readOnly = true)
    public PageResponse<JobSummaryResponse> search(String email, String keyword, String location,
                                                   JobType jobType, String skill, int page, int size) {
        Specification<Job> spec = Specification.where(JobSpecifications.isActive());
        if (hasText(keyword)) spec = spec.and(JobSpecifications.keyword(keyword.trim()));
        if (hasText(location)) spec = spec.and(JobSpecifications.location(location.trim()));
        if (jobType != null) spec = spec.and(JobSpecifications.jobType(jobType));
        if (hasText(skill)) spec = spec.and(JobSpecifications.hasSkill(SkillNormalizer.normalize(skill)));

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);      // never allow huge pages
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"));
        Page<Job> jobs = jobRepository.findAll(spec, PageRequest.of(safePage, safeSize, sort));

        // One query for the skills of ALL jobs on this page (avoids N+1).
        List<Long> ids = jobs.getContent().stream().map(Job::getId).toList();
        Map<Long, List<JobSkill>> skillsByJob = ids.isEmpty() ? Map.of()
                : jobSkillRepository.fetchByJobIds(ids).stream()
                        .collect(Collectors.groupingBy(js -> js.getJob().getId()));

        Set<String> userKeys = userSkillKeys(email);
        Page<JobSummaryResponse> mapped = jobs.map(job -> {
            MatchResult m = matchService.calculate(userKeys, skillsByJob.getOrDefault(job.getId(), List.of()));
            return JobMapper.toSummary(job, m.score(), m.missingRequired().size());
        });
        return PageResponse.from(mapped);
    }

    @Transactional(readOnly = true)
    public JobDetailResponse getJob(String email, Long id) {
        Job job = findActiveJob(id);
        List<JobSkill> skills = jobSkillRepository.fetchByJobIds(List.of(id));
        MatchResult m = matchService.calculate(userSkillKeys(email), skills);
        usageTrackingService.recordByEmail(email, UsageEventType.JOB_VIEWED, id);
        return JobMapper.toDetail(job, skills, m.score());
    }

    @Transactional(readOnly = true)
    public SkillGapResponse getMatch(String email, Long id) {
        Job job = findActiveJob(id);
        List<JobSkill> skills = jobSkillRepository.fetchByJobIds(List.of(id));
        MatchResult m = matchService.calculate(userSkillKeys(email), skills);

        int requiredTotal = m.matchedRequired().size() + m.missingRequired().size();
        int preferredTotal = m.matchedPreferred().size() + m.missingPreferred().size();
        String readiness = MatchService.readiness(m.score());
        String summary = String.format(
                "You match %d of %d required skills and %d of %d preferred skills. Overall match: %d%% (%s).",
                m.matchedRequired().size(), requiredTotal,
                m.matchedPreferred().size(), preferredTotal, m.score(), readiness);
        usageTrackingService.recordByEmail(email, UsageEventType.MATCH_VIEWED, id);
        
        return new SkillGapResponse(id, job.getTitle(), job.getCompany(), m.score(), readiness,
                job.getMinExperienceYears(),
                m.matchedRequired(), m.missingRequired(), m.matchedPreferred(), m.missingPreferred(),
                buildSuggestions(m), summary);
    }

    // ---------- helpers ----------

    private Job findActiveJob(Long id) {
        return jobRepository.findById(id)
                .filter(Job::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
    }

    /** The user's skills as normalized names. A user with no profile simply has no skills. */
    private Set<String> userSkillKeys(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return profileRepository.findByUserId(user.getId())
                .map(p -> p.getSkills().stream().map(Skill::getNormalizedName).collect(Collectors.toSet()))
                .orElse(Set.of());
    }

    private List<String> buildSuggestions(MatchResult m) {
        List<String> out = new ArrayList<>();
        m.missingRequired().stream().limit(5).forEach(s ->
                out.add("Learn " + s + " (required for this role). Build a small project with it and add it to your resume."));
        m.missingPreferred().stream().limit(3).forEach(s ->
                out.add(s + " is a nice-to-have. Learning it would make your application stronger."));
        if (out.isEmpty()) {
            out.add("You cover every listed skill. Focus on strong project descriptions and interview practice.");
        }
        return out;
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}