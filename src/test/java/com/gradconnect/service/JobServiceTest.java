package com.gradconnect.service;

import com.gradconnect.dto.SkillGapResponse;
import com.gradconnect.entity.*;
import com.gradconnect.exception.ResourceNotFoundException;
import com.gradconnect.repository.JobRepository;
import com.gradconnect.repository.JobSkillRepository;
import com.gradconnect.repository.UserProfileRepository;
import com.gradconnect.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock private JobRepository jobRepository;
    @Mock private JobSkillRepository jobSkillRepository;
    @Mock private UserRepository userRepository;
    @Mock private UserProfileRepository profileRepository;
    @Spy  private MatchService matchService = new MatchService();   // real calculation, no mock
    @Mock private UsageTrackingService usageTrackingService;

    @InjectMocks private JobService jobService;

    private final User user = new User("Asha Rao", "asha@example.com", "HASH", Role.USER);

    @Test
    void getMatch_returnsGapScoreAndSuggestions() {
        UserProfile profile = new UserProfile(user);
        profile.replaceSkills(Set.of(new Skill("Java"), new Skill("MySQL")));

        Job job = new Job("Java Developer", "Acme", "Hyderabad", JobType.FULL_TIME, 0, "desc", null, null);
        List<JobSkill> skills = List.of(
                new JobSkill(job, new Skill("Java"), true),
                new JobSkill(job, new Skill("Spring Boot"), true),
                new JobSkill(job, new Skill("MySQL"), true),
                new JobSkill(job, new Skill("Docker"), false));

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user));
        when(profileRepository.findByUserId(any())).thenReturn(Optional.of(profile));
        when(jobSkillRepository.fetchByJobIds(any())).thenReturn(skills);

        SkillGapResponse r = jobService.getMatch("asha@example.com", 1L);

        assertEquals(57, r.matchScore());
        assertEquals("Good potential", r.readiness());
        assertEquals(List.of("Spring Boot"), r.missingRequiredSkills());
        assertEquals(List.of("Docker"), r.missingPreferredSkills());
        assertTrue(r.suggestions().get(0).contains("Spring Boot"));
    }

    @Test
    void getJob_inactiveJob_throwsNotFound() {
        Job job = new Job("Old Job", "Acme", null, JobType.FULL_TIME, 0, "desc", null, null);
        job.deactivate();
        when(jobRepository.findById(5L)).thenReturn(Optional.of(job));

        assertThrows(ResourceNotFoundException.class, () -> jobService.getJob("asha@example.com", 5L));
    }
}