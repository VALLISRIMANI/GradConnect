package com.gradconnect.service;

import com.gradconnect.dto.MatchResult;
import com.gradconnect.dto.UserDashboardResponse;
import com.gradconnect.dto.UserDashboardResponse.MissingSkill;
import com.gradconnect.dto.UserDashboardResponse.RecentActivity;
import com.gradconnect.dto.UserDashboardResponse.TopMatch;
import com.gradconnect.entity.*;
import com.gradconnect.exception.ResourceNotFoundException;
import com.gradconnect.mapper.ApplicationMapper;
import com.gradconnect.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final JobApplicationRepository applicationRepository;
    private final ApplicationHistoryRepository historyRepository;
    private final UsageEventRepository usageEventRepository;
    private final JobRepository jobRepository;
    private final JobSkillRepository jobSkillRepository;
    private final MatchService matchService;

    public DashboardService(UserRepository userRepository,
                            UserProfileRepository profileRepository,
                            JobApplicationRepository applicationRepository,
                            ApplicationHistoryRepository historyRepository,
                            UsageEventRepository usageEventRepository,
                            JobRepository jobRepository,
                            JobSkillRepository jobSkillRepository,
                            MatchService matchService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.usageEventRepository = usageEventRepository;
        this.jobRepository = jobRepository;
        this.jobSkillRepository = jobSkillRepository;
        this.matchService = matchService;
    }

    @Transactional(readOnly = true)
    public UserDashboardResponse getUserDashboard(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Long uid = user.getId();

        Map<String, Long> byStatus = ApplicationMapper.statusCounts(applicationRepository.countByStatusForUser(uid));
        long saved = byStatus.get(ApplicationStatus.SAVED.name());
        long totalTracked = byStatus.values().stream().mapToLong(Long::longValue).sum();

        long jobsViewed = usageEventRepository.countDistinctReferences(uid, UsageEventType.JOB_VIEWED);
        long interviews = historyRepository.countApplicationsThatReached(uid, ApplicationStatus.INTERVIEW);
        long offers = historyRepository.countApplicationsThatReached(uid, ApplicationStatus.OFFER);

        List<RecentActivity> recent = historyRepository.findRecentForUser(uid, PageRequest.of(0, 5)).stream()
                .map(h -> new RecentActivity(h.getApplication().getId(),
                        h.getApplication().getJob().getTitle(), h.getApplication().getJob().getCompany(),
                        h.getFromStatus(), h.getToStatus(), h.getChangedAt()))
                .toList();

        // Match information across the newest active jobs
        Set<String> userKeys = profileRepository.findByUserId(uid)
                .map(p -> p.getSkills().stream().map(Skill::getNormalizedName).collect(Collectors.toSet()))
                .orElse(Set.of());

        List<TopMatch> topMatches = List.of();
        List<MissingSkill> topMissing = List.of();

        List<Job> jobs = jobRepository.findTop200ByActiveTrueOrderByCreatedAtDesc();
        if (!jobs.isEmpty()) {
            List<Long> ids = jobs.stream().map(Job::getId).toList();
            Map<Long, List<JobSkill>> skillsByJob = jobSkillRepository.fetchByJobIds(ids).stream()
                    .collect(Collectors.groupingBy(js -> js.getJob().getId()));

            List<TopMatch> all = new ArrayList<>();
            Map<String, Long> missingCounts = new HashMap<>();
            for (Job job : jobs) {
                MatchResult m = matchService.calculate(userKeys, skillsByJob.getOrDefault(job.getId(), List.of()));
                all.add(new TopMatch(job.getId(), job.getTitle(), job.getCompany(), m.score()));
                m.missingRequired().forEach(s -> missingCounts.merge(s, 1L, Long::sum));
            }
            topMatches = all.stream()
                    .sorted(Comparator.comparingInt(TopMatch::matchScore).reversed())
                    .limit(5).toList();
            topMissing = missingCounts.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                            .thenComparing(Map.Entry.<String, Long>comparingByKey()))
                    .limit(5)
                    .map(e -> new MissingSkill(e.getKey(), e.getValue()))
                    .toList();
        }

        return new UserDashboardResponse(jobsViewed, saved, totalTracked - saved, interviews, offers,
                byStatus, recent, topMatches, topMissing);
    }
}