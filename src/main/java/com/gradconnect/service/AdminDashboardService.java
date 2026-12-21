package com.gradconnect.service;

import com.gradconnect.dto.AdminDashboardResponse;
import com.gradconnect.dto.UsageDashboardResponse;
import com.gradconnect.dto.UsageDashboardResponse.DailyCount;
import com.gradconnect.dto.UsageDashboardResponse.JobViews;
import com.gradconnect.entity.ApplicationStatus;
import com.gradconnect.entity.Job;
import com.gradconnect.entity.UsageEventType;
import com.gradconnect.mapper.ApplicationMapper;
import com.gradconnect.repository.JobApplicationRepository;
import com.gradconnect.repository.JobRepository;
import com.gradconnect.repository.UsageEventRepository;
import com.gradconnect.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final UsageEventRepository usageEventRepository;

    public AdminDashboardService(UserRepository userRepository,
                                 JobRepository jobRepository,
                                 JobApplicationRepository applicationRepository,
                                 UsageEventRepository usageEventRepository) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.usageEventRepository = usageEventRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        LocalDateTime now = LocalDateTime.now();
        Map<String, Long> byStatus = ApplicationMapper.statusCounts(applicationRepository.countByStatusAll());
        long saved = byStatus.get(ApplicationStatus.SAVED.name());
        long tracked = byStatus.values().stream().mapToLong(Long::longValue).sum();

        return new AdminDashboardResponse(
                userRepository.count(),
                userRepository.countByCreatedAtAfter(now.minusDays(7)),
                userRepository.countByLastLoginAtAfter(now.minusDays(30)),
                jobRepository.count(),
                jobRepository.countByActiveTrue(),
                tracked - saved,
                byStatus);
    }

    @Transactional(readOnly = true)
    public UsageDashboardResponse getUsage(int days) {
        int safeDays = Math.min(Math.max(days, 1), 90);
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.minusDays(safeDays - 1L);
        LocalDateTime since = firstDay.atStartOfDay();

        // Daily active users, with 0 for days that had no activity
        Map<LocalDate, Long> perDay = new HashMap<>();
        for (Object[] row : usageEventRepository.dailyActiveUsers(since)) {
            perDay.put(toLocalDate(row[0]), ((Number) row[1]).longValue());
        }
        List<DailyCount> daily = new ArrayList<>();
        for (LocalDate d = firstDay; !d.isAfter(today); d = d.plusDays(1)) {
            daily.add(new DailyCount(d, perDay.getOrDefault(d, 0L)));
        }

        // Events by type, with 0 for types that never happened
        Map<String, Long> byType = new LinkedHashMap<>();
        for (UsageEventType t : UsageEventType.values()) byType.put(t.name(), 0L);
        for (Object[] row : usageEventRepository.countByType(since)) {
            byType.put(((UsageEventType) row[0]).name(), ((Number) row[1]).longValue());
        }

        // Most viewed jobs
        List<Object[]> top = usageEventRepository.topReferences(UsageEventType.JOB_VIEWED, since, PageRequest.of(0, 5));
        List<Long> jobIds = top.stream().map(r -> ((Number) r[0]).longValue()).toList();
        Map<Long, Job> jobsById = jobRepository.findAllById(jobIds).stream()
                .collect(Collectors.toMap(Job::getId, j -> j));
        List<JobViews> topViewed = new ArrayList<>();
        for (Object[] row : top) {
            Job job = jobsById.get(((Number) row[0]).longValue());
            if (job != null) {
                topViewed.add(new JobViews(job.getId(), job.getTitle(), job.getCompany(), ((Number) row[1]).longValue()));
            }
        }

        return new UsageDashboardResponse(safeDays, usageEventRepository.countActiveUsersSince(since),
                daily, byType, topViewed);
    }

    private static LocalDate toLocalDate(Object value) {
        if (value instanceof java.sql.Date d) return d.toLocalDate();
        return LocalDate.parse(value.toString().substring(0, 10));
    }
}