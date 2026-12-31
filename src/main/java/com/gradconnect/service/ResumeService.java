package com.gradconnect.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gradconnect.ai.AnalysisResult;
import com.gradconnect.ai.ExtractedResume;
import com.gradconnect.ai.ResumeAiService;
import com.gradconnect.dto.*;
import com.gradconnect.entity.*;
import com.gradconnect.exception.ApiException;
import com.gradconnect.exception.BadRequestException;
import com.gradconnect.exception.ResourceNotFoundException;
import com.gradconnect.repository.ResumeAnalysisRepository;
import com.gradconnect.repository.ResumeRepository;
import com.gradconnect.repository.UserRepository;
import com.gradconnect.util.PdfTextExtractor;
import com.gradconnect.util.ResumeChecker;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

/**
 * NOTE: upload / extract / analyze are deliberately NOT @Transactional.
 * They call an external AI service that can take many seconds, and a transaction would keep a
 * database connection busy the whole time. Each repository call is its own short transaction.
 */
@Service
public class ResumeService {

    static final int MAX_RESUMES_PER_USER = 5;
    static final int MAX_PAGES = 10;
    static final int MAX_STORED_TEXT_CHARS = 60_000;
    static final int PREVIEW_CHARS = 1_500;

    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService;
    private final PdfTextExtractor pdfTextExtractor;
    private final ResumeAiService resumeAiService;
    private final AiQuotaService aiQuotaService;
    private final UsageTrackingService usageTrackingService;
    private final ObjectMapper mapper = new ObjectMapper();

    public ResumeService(ResumeRepository resumeRepository,
                         ResumeAnalysisRepository analysisRepository,
                         UserRepository userRepository,
                         ProfileService profileService,
                         PdfTextExtractor pdfTextExtractor,
                         ResumeAiService resumeAiService,
                         AiQuotaService aiQuotaService,
                         UsageTrackingService usageTrackingService) {
        this.resumeRepository = resumeRepository;
        this.analysisRepository = analysisRepository;
        this.userRepository = userRepository;
        this.profileService = profileService;
        this.pdfTextExtractor = pdfTextExtractor;
        this.resumeAiService = resumeAiService;
        this.aiQuotaService = aiQuotaService;
        this.usageTrackingService = usageTrackingService;
    }

    // ------------------------------------------------------------------ upload + extraction

    public ResumeDetailResponse upload(String email, MultipartFile file) {
        User user = findUser(email);

        if (resumeRepository.countByUserId(user.getId()) >= MAX_RESUMES_PER_USER) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "You can keep up to " + MAX_RESUMES_PER_USER + " resumes. Delete one first.");
        }
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please choose a PDF file to upload");
        }
        String fileName = cleanFileName(file.getOriginalFilename());
        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new BadRequestException("Only PDF files are allowed");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Could not read the uploaded file");
        }
        if (!PdfTextExtractor.looksLikePdf(bytes)) {
            throw new BadRequestException("The file is not a valid PDF");
        }

        PdfTextExtractor.PdfContent pdf = pdfTextExtractor.extract(bytes, MAX_PAGES, MAX_STORED_TEXT_CHARS);
        Resume saved = resumeRepository.save(
                new Resume(user, fileName, bytes.length, pdf.pageCount(), pdf.text()));
        usageTrackingService.record(user.getId(), UsageEventType.RESUME_UPLOADED, saved.getId());

        // "Fail soft": even if the AI is down, the user keeps the uploaded resume.
        return runExtraction(user, saved.getId(), saved.getExtractedText(), true);
    }

    /** Re-runs AI extraction (for example after a failure). Unlike upload, a failure here is an error response. */
    public ResumeDetailResponse extract(String email, Long id) {
        User user = findUser(email);
        Resume resume = findOwned(user, id);
        return runExtraction(user, id, resume.getExtractedText(), false);
    }

    private ResumeDetailResponse runExtraction(User user, Long resumeId, String text, boolean failSoft) {
        String warning = null;
        try {
            aiQuotaService.consume(user.getId());
            ExtractedResume data = resumeAiService.extract(text);
            resumeRepository.updateExtraction(resumeId, toJson(data), ResumeStatus.DATA_EXTRACTED, LocalDateTime.now());
        } catch (ApiException e) {
            resumeRepository.markFailed(resumeId, ResumeStatus.EXTRACTION_FAILED, LocalDateTime.now());
            if (!failSoft) throw e;
            warning = "Your resume text was saved, but AI extraction failed: " + e.getMessage()
                    + " You can retry with POST /api/resumes/" + resumeId + "/extract";
        }
        Resume fresh = resumeRepository.findByIdAndUserId(resumeId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
        return toDetail(fresh, warning);
    }

    // ------------------------------------------------------------------ read

    public List<ResumeSummaryResponse> list(String email) {
        User user = findUser(email);
        return resumeRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(this::toSummary)
                .toList();
    }

    public ResumeDetailResponse get(String email, Long id) {
        User user = findUser(email);
        return toDetail(findOwned(user, id), null);
    }

    // ------------------------------------------------------------------ apply to profile

    /** One transaction: either every selected section is applied, or none. (No AI call in here.) */
    @Transactional
    public ProfileResponse applyToProfile(String email, Long id, ApplyToProfileRequest request) {
        if (!request.applySkills() && !request.applyEducation() && !request.applyProjects()) {
            throw new BadRequestException("Choose at least one section to apply");
        }
        User user = findUser(email);
        Resume resume = findOwned(user, id);
        ExtractedResume data = readExtracted(resume);
        if (data == null) {
            throw new BadRequestException("This resume has no extracted data yet. Run extraction first.");
        }

        if (request.applySkills() && !data.skills().isEmpty()) {
            // Merge: existing skills + extracted skills (duplicates collapse inside replaceSkills)
            Set<String> merged = new LinkedHashSet<>(profileService.getProfile(email).skills());
            merged.addAll(data.skills());
            profileService.replaceSkills(email, merged.stream().limit(60).toList());
        }
        // Safety rule: never replace a list with an EMPTY one, or a failed extraction would erase the profile.
        if (request.applyEducation() && !data.education().isEmpty()) {
            profileService.replaceEducations(email, data.education().stream()
                    .map(e -> new EducationDto(e.institution(), e.degree(), e.fieldOfStudy(),
                            e.startYear(), e.endYear(), e.grade()))
                    .toList());
        }
        if (request.applyProjects() && !data.projects().isEmpty()) {
            profileService.replaceProjects(email, data.projects().stream()
                    .map(p -> new ProjectDto(p.title(), p.description(), p.techStack(), p.url()))
                    .toList());
        }
        return profileService.getProfile(email);
    }

    // ------------------------------------------------------------------ analysis

    public ResumeAnalysisResponse analyze(String email, Long id, String requestedRole) {
        User user = findUser(email);
        Resume resume = findOwned(user, id);

        String role = clean(requestedRole);
        if (role == null) role = clean(profileService.getProfile(email).targetRole());
        if (role == null) {
            throw new BadRequestException("Send a targetRole in the request body, or set one in your profile");
        }

        aiQuotaService.consume(user.getId());
        AnalysisResult feedback = resumeAiService.analyze(resume.getExtractedText(), role);

        ResumeAnalysis saved = analysisRepository.save(new ResumeAnalysis(resume, role, toJson(feedback)));
        usageTrackingService.record(user.getId(), UsageEventType.RESUME_ANALYZED, id);

        return new ResumeAnalysisResponse(saved.getId(), id, role, feedback,
                ResumeChecker.run(resume.getExtractedText()), saved.getCreatedAt());
    }

    public List<ResumeAnalysisResponse> listAnalyses(String email, Long id) {
        User user = findUser(email);
        Resume resume = findOwned(user, id);
        var checks = ResumeChecker.run(resume.getExtractedText());   // same text, same checks
        return analysisRepository.findTop10ByResumeIdOrderByCreatedAtDescIdDesc(id).stream()
                .map(a -> new ResumeAnalysisResponse(a.getId(), id, a.getTargetRole(),
                        fromJson(a.getResultJson(), AnalysisResult.class), checks, a.getCreatedAt()))
                .toList();
    }

    // ------------------------------------------------------------------ delete

    @Transactional
    public void delete(String email, Long id) {
        User user = findUser(email);
        Resume resume = findOwned(user, id);
        analysisRepository.deleteByResumeId(id);
        resumeRepository.delete(resume);
    }

    // ------------------------------------------------------------------ helpers

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /** 404 (not 403) when missing OR owned by someone else. */
    private Resume findOwned(User user, Long id) {
        return resumeRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
    }

    /** Keeps only a safe display name: no folders, no odd characters. */
    private static String cleanFileName(String original) {
        String name = original == null ? "resume.pdf" : original.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).replaceAll("[^A-Za-z0-9._ ()-]", "_").trim();
        if (name.isEmpty()) name = "resume.pdf";
        return name.length() > 120 ? name.substring(name.length() - 120) : name;
    }

    private static String clean(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private ResumeSummaryResponse toSummary(Resume r) {
        return new ResumeSummaryResponse(r.getId(), r.getFileName(), r.getFileSizeBytes(), r.getPageCount(),
                r.getStatus(), r.getExtractedText().length(), r.getCreatedAt());
    }

    private ResumeDetailResponse toDetail(Resume r, String warning) {
        String text = r.getExtractedText();
        String preview = text.length() > PREVIEW_CHARS ? text.substring(0, PREVIEW_CHARS) + "..." : text;
        return new ResumeDetailResponse(r.getId(), r.getFileName(), r.getFileSizeBytes(), r.getPageCount(),
                r.getStatus(), text.length(), preview, readExtracted(r), warning, r.getCreatedAt());
    }

    private ExtractedResume readExtracted(Resume r) {
        if (r.getExtractedDataJson() == null) return null;
        try {
            return mapper.readValue(r.getExtractedDataJson(), ExtractedResume.class);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    private String toJson(Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not convert to JSON", e);
        }
    }

    private <T> T fromJson(String json, Class<T> type) {
        try {
            return mapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Stored JSON is corrupted", e);
        }
    }
}