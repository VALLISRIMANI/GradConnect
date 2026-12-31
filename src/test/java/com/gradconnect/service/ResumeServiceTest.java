package com.gradconnect.service;

import com.gradconnect.dto.*;
import com.gradconnect.entity.*;
import com.gradconnect.exception.ApiException;
import com.gradconnect.exception.BadRequestException;
import com.gradconnect.ai.ResumeAiService;
import com.gradconnect.repository.ResumeAnalysisRepository;
import com.gradconnect.repository.ResumeRepository;
import com.gradconnect.repository.UserRepository;
import com.gradconnect.util.PdfTextExtractor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResumeServiceTest {

    @Mock private ResumeRepository resumeRepository;
    @Mock private ResumeAnalysisRepository analysisRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProfileService profileService;
    @Mock private PdfTextExtractor pdfTextExtractor;
    @Mock private ResumeAiService resumeAiService;
    @Mock private AiQuotaService aiQuotaService;
    @Mock private UsageTrackingService usageTrackingService;

    @InjectMocks private ResumeService resumeService;

    private final User user = new User("Asha Rao", "asha@example.com", "HASH", Role.USER);

    @BeforeEach
    void setUp() {
        lenient().when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user));
    }

    @Test
    void upload_nonPdfFile_throwsBadRequest() {
        MockMultipartFile file = new MockMultipartFile("file", "resume.docx", "application/msword", "hello".getBytes());

        assertThrows(BadRequestException.class, () -> resumeService.upload("asha@example.com", file));
        verifyNoInteractions(pdfTextExtractor, resumeAiService);
    }

    @Test
    void upload_aiFails_resumeIsStillSavedAndWarningReturned() {
        MockMultipartFile file = new MockMultipartFile("file", "resume.pdf", "application/pdf",
                "%PDF-1.4 fake".getBytes());
        AtomicReference<Resume> saved = new AtomicReference<>();

        when(pdfTextExtractor.extract(any(), anyInt(), anyInt()))
                .thenReturn(new PdfTextExtractor.PdfContent("Java developer", 1));
        when(resumeRepository.save(any(Resume.class))).thenAnswer(inv -> {
            Resume r = inv.getArgument(0);
            ReflectionTestUtils.setField(r, "id", 7L);
            saved.set(r);
            return r;
        });
        when(resumeAiService.extract(anyString()))
                .thenThrow(new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "AI is busy."));
        when(resumeRepository.findByIdAndUserId(eq(7L), any())).thenAnswer(inv -> Optional.of(saved.get()));

        ResumeDetailResponse response = resumeService.upload("asha@example.com", file);

        assertNotNull(response.warning());
        assertTrue(response.warning().contains("AI is busy."));
        verify(resumeRepository).markFailed(eq(7L), eq(ResumeStatus.EXTRACTION_FAILED), any());
    }

    @Test
    void apply_mergesSkills_andNeverWipesEducationWhenNothingWasExtracted() {
        Resume resume = new Resume(user, "resume.pdf", 100, 1, "text");
        ReflectionTestUtils.setField(resume, "extractedDataJson",
                "{\"summary\":null,\"skills\":[\"Spring Boot\"],\"education\":[],"
                + "\"experience\":[],\"projects\":[],\"certifications\":[]}");
        when(resumeRepository.findByIdAndUserId(eq(3L), any())).thenReturn(Optional.of(resume));
        when(profileService.getProfile("asha@example.com")).thenReturn(new ProfileResponse(
                "Asha Rao", "asha@example.com", null, null, null, null, null, null, null,
                List.of(), List.of(), List.of(), List.of("Java"), null));

        resumeService.applyToProfile("asha@example.com", 3L, new ApplyToProfileRequest(true, true, false));

        verify(profileService).replaceSkills(eq("asha@example.com"),
                argThat(list -> list.contains("Java") && list.contains("Spring Boot")));
        verify(profileService, never()).replaceEducations(any(), any());
    }
}