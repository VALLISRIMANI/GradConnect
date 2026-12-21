package com.gradconnect.service;

import com.gradconnect.dto.*;
import com.gradconnect.entity.*;
import com.gradconnect.exception.BadRequestException;
import com.gradconnect.exception.ConflictException;
import com.gradconnect.exception.ResourceNotFoundException;
import com.gradconnect.mapper.ApplicationMapper;
import com.gradconnect.repository.JobApplicationRepository;
import com.gradconnect.repository.JobRepository;
import com.gradconnect.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final UsageTrackingService usageTrackingService;

    public ApplicationService(JobApplicationRepository applicationRepository,
                              JobRepository jobRepository,
                              UserRepository userRepository,
                              UsageTrackingService usageTrackingService) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.usageTrackingService = usageTrackingService;
    }

    @Transactional
    public ApplicationDetailResponse create(String email, CreateApplicationRequest r) {
        User user = findUser(email);
        Job job = jobRepository.findById(r.jobId())
                .filter(Job::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (applicationRepository.existsByUserIdAndJobId(user.getId(), job.getId())) {
            throw new ConflictException("You already have an application for this job");
        }

        ApplicationStatus initial = r.status() == null ? ApplicationStatus.SAVED : r.status();
        if (initial != ApplicationStatus.SAVED && initial != ApplicationStatus.APPLIED) {
            throw new BadRequestException("A new application can only start as SAVED or APPLIED");
        }

        JobApplication app = applicationRepository.save(
                new JobApplication(user, job, initial, clean(r.notes())));
        usageTrackingService.record(user.getId(), UsageEventType.APPLICATION_CREATED, job.getId());
        return ApplicationMapper.toDetail(app);
    }

    @Transactional(readOnly = true)
    public PageResponse<ApplicationSummaryResponse> list(String email, ApplicationStatus status, int page, int size) {
        User user = findUser(email);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "updatedAt").and(Sort.by(Sort.Direction.DESC, "id")));

        var result = status == null
                ? applicationRepository.findByUserId(user.getId(), pageable)
                : applicationRepository.findByUserIdAndStatus(user.getId(), status, pageable);
        return PageResponse.from(result.map(ApplicationMapper::toSummary));
    }

    @Transactional(readOnly = true)
    public ApplicationDetailResponse get(String email, Long id) {
        User user = findUser(email);
        return ApplicationMapper.toDetail(findOwned(user, id));
    }

    @Transactional
    public ApplicationDetailResponse updateStatus(String email, Long id, UpdateStatusRequest r) {
        User user = findUser(email);
        JobApplication app = findOwned(user, id);

        ApplicationStatus current = app.getStatus();
        ApplicationStatus next = r.status();

        if (next == current) {
            throw new BadRequestException("Application is already in status " + current);
        }
        if (!current.canMoveTo(next)) {
            String allowed = current.allowedNext().isEmpty()
                    ? "none (this application is closed)" : current.allowedNext().toString();
            throw new BadRequestException(
                    "Cannot move from " + current + " to " + next + ". Allowed next: " + allowed);
        }

        app.changeStatus(next, clean(r.note()));     // saved automatically when the transaction commits
        usageTrackingService.record(user.getId(), UsageEventType.APPLICATION_STATUS_CHANGED, app.getId());
        return ApplicationMapper.toDetail(app);
    }

    @Transactional
    public ApplicationDetailResponse updateNotes(String email, Long id, UpdateNotesRequest r) {
        User user = findUser(email);
        JobApplication app = findOwned(user, id);
        app.updateNotes(clean(r.notes()));
        return ApplicationMapper.toDetail(app);
    }

    @Transactional
    public void delete(String email, Long id) {
        User user = findUser(email);
        applicationRepository.delete(findOwned(user, id));   // history rows are removed by cascade
    }

    // ---------- helpers ----------

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /** 404 (not 403) when the application is missing OR belongs to someone else. */
    private JobApplication findOwned(User user, Long id) {
        return applicationRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
    }

    private static String clean(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}