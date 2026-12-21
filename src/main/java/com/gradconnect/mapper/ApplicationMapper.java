package com.gradconnect.mapper;

import com.gradconnect.dto.ApplicationDetailResponse;
import com.gradconnect.dto.ApplicationSummaryResponse;
import com.gradconnect.dto.HistoryEntryResponse;
import com.gradconnect.entity.ApplicationStatus;
import com.gradconnect.entity.Job;
import com.gradconnect.entity.JobApplication;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ApplicationMapper {

    private ApplicationMapper() { }

    public static ApplicationSummaryResponse toSummary(JobApplication a) {
        Job j = a.getJob();
        return new ApplicationSummaryResponse(a.getId(), j.getId(), j.getTitle(), j.getCompany(),
                a.getStatus(), a.getAppliedAt(), a.getUpdatedAt());
    }

    public static ApplicationDetailResponse toDetail(JobApplication a) {
        Job j = a.getJob();
        List<HistoryEntryResponse> history = a.getHistory().stream()
                .map(h -> new HistoryEntryResponse(h.getFromStatus(), h.getToStatus(), h.getNote(), h.getChangedAt()))
                .toList();
        return new ApplicationDetailResponse(a.getId(), j.getId(), j.getTitle(), j.getCompany(), j.getLocation(),
                a.getStatus(), a.getNotes(), a.getAppliedAt(), a.getCreatedAt(), a.getUpdatedAt(),
                List.copyOf(a.getStatus().allowedNext()), history);
    }

    /** Turns "status, count" rows into an ordered map, with 0 for statuses that have no rows. */
    public static Map<String, Long> statusCounts(List<Object[]> rows) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            result.put(s.name(), 0L);
        }
        for (Object[] row : rows) {
            result.put(((ApplicationStatus) row[0]).name(), ((Number) row[1]).longValue());
        }
        return result;
    }
}