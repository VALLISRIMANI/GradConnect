package com.gradconnect.service;

import com.gradconnect.dto.JobDetailResponse;
import com.gradconnect.dto.JobRequest;
import com.gradconnect.dto.JobSummaryResponse;
import com.gradconnect.dto.PageResponse;
import com.gradconnect.entity.Job;
import com.gradconnect.entity.Skill;
import com.gradconnect.exception.BadRequestException;
import com.gradconnect.exception.ResourceNotFoundException;
import com.gradconnect.mapper.JobMapper;
import com.gradconnect.repository.JobRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Service
public class AdminJobService {

    private final JobRepository jobRepository;
    private final SkillService skillService;

    public AdminJobService(JobRepository jobRepository, SkillService skillService) {
        this.jobRepository = jobRepository;
        this.skillService = skillService;
    }

    @Transactional
    public JobDetailResponse create(JobRequest r) {
        Job job = new Job(r.title().trim(), r.company().trim(), clean(r.location()), r.jobType(),
                r.minExperienceYears(), r.description().trim(), clean(r.eligibility()), clean(r.applyUrl()));
        applySkills(job, r);
        jobRepository.save(job);
        return JobMapper.toDetail(job, job.getJobSkills(), null);
    }

    @Transactional
    public JobDetailResponse update(Long id, JobRequest r) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        job.updateDetails(r.title().trim(), r.company().trim(), clean(r.location()), r.jobType(),
                r.minExperienceYears(), r.description().trim(), clean(r.eligibility()), clean(r.applyUrl()));
        applySkills(job, r);
        return JobMapper.toDetail(job, job.getJobSkills(), null);
    }

    /** Soft delete: the job disappears for users but stays in the database. */
    @Transactional
    public void deactivate(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        job.deactivate();
    }

    @Transactional(readOnly = true)
    public PageResponse<JobSummaryResponse> list(int page, int size) {
        PageRequest pr = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));
        return PageResponse.from(jobRepository.findAll(pr).map(j -> JobMapper.toSummary(j, null, null)));
    }

    private void applySkills(Job job, JobRequest r) {
        Set<Skill> required = skillService.findOrCreate(r.requiredSkills());
        Set<Skill> preferred = skillService.findOrCreate(r.preferredSkills());
        if (required.isEmpty() && preferred.isEmpty()) {
            throw new BadRequestException("A job needs at least one skill");
        }
        Map<Skill, Boolean> wanted = new LinkedHashMap<>();
        preferred.forEach(s -> wanted.put(s, false));
        required.forEach(s -> wanted.put(s, true));      // if a skill is in both lists, "required" wins
        job.replaceSkills(wanted);
    }

    private static String clean(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}