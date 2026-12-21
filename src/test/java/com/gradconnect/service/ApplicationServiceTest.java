package com.gradconnect.service;

import com.gradconnect.dto.ApplicationDetailResponse;
import com.gradconnect.dto.CreateApplicationRequest;
import com.gradconnect.dto.UpdateStatusRequest;
import com.gradconnect.entity.*;
import com.gradconnect.exception.BadRequestException;
import com.gradconnect.exception.ConflictException;
import com.gradconnect.exception.ResourceNotFoundException;
import com.gradconnect.repository.JobApplicationRepository;
import com.gradconnect.repository.JobRepository;
import com.gradconnect.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock private JobApplicationRepository applicationRepository;
    @Mock private JobRepository jobRepository;
    @Mock private UserRepository userRepository;
    @Mock private UsageTrackingService usageTrackingService;

    @InjectMocks private ApplicationService applicationService;

    private final User user = new User("Asha Rao", "asha@example.com", "HASH", Role.USER);
    private final Job job = new Job("Java Developer", "Acme", "Hyderabad", JobType.FULL_TIME, 0, "desc", null, null);

    @BeforeEach
    void setUp() {
        lenient().when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user));
    }

    @Test
    void create_duplicate_throwsConflict() {
        when(jobRepository.findById(5L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByUserIdAndJobId(any(), any())).thenReturn(true);

        assertThrows(ConflictException.class, () ->
                applicationService.create("asha@example.com", new CreateApplicationRequest(5L, null, null)));
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void create_startingAsOffer_throwsBadRequest() {
        when(jobRepository.findById(5L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByUserIdAndJobId(any(), any())).thenReturn(false);

        assertThrows(BadRequestException.class, () ->
                applicationService.create("asha@example.com",
                        new CreateApplicationRequest(5L, ApplicationStatus.OFFER, null)));
    }

    @Test
    void updateStatus_validMove_addsHistoryEntry() {
        JobApplication app = new JobApplication(user, job, ApplicationStatus.APPLIED, null);
        when(applicationRepository.findByIdAndUserId(any(), any())).thenReturn(Optional.of(app));

        ApplicationDetailResponse r = applicationService.updateStatus("asha@example.com", 1L,
                new UpdateStatusRequest(ApplicationStatus.INTERVIEW, "Round 1"));

        assertEquals(ApplicationStatus.INTERVIEW, r.status());
        assertEquals(2, r.history().size());                           // created + moved
        assertEquals(ApplicationStatus.APPLIED, r.history().get(1).fromStatus());
        assertTrue(r.allowedNextStatuses().contains(ApplicationStatus.SELECTED));
    }

    @Test
    void updateStatus_invalidMove_throwsBadRequest() {
        JobApplication app = new JobApplication(user, job, ApplicationStatus.SAVED, null);
        when(applicationRepository.findByIdAndUserId(any(), any())).thenReturn(Optional.of(app));

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                applicationService.updateStatus("asha@example.com", 1L,
                        new UpdateStatusRequest(ApplicationStatus.OFFER, null)));
        assertTrue(ex.getMessage().contains("Cannot move from SAVED to OFFER"));
    }

    @Test
    void get_applicationOfAnotherUser_throwsNotFound() {
        when(applicationRepository.findByIdAndUserId(any(), any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> applicationService.get("asha@example.com", 99L));
    }
}