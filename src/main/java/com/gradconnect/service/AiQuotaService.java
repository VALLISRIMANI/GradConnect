package com.gradconnect.service;

import com.gradconnect.entity.UsageEvent;
import com.gradconnect.entity.UsageEventType;
import com.gradconnect.exception.ApiException;
import com.gradconnect.repository.UsageEventRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Daily cap on AI calls per user: protects the free-tier quota from one user (or a script). */
@Service
public class AiQuotaService {

    private final UsageEventRepository eventRepository;
    private final int dailyLimit;

    public AiQuotaService(UsageEventRepository eventRepository,
                          @Value("${app.ai.daily-limit-per-user:20}") int dailyLimit) {
        this.eventRepository = eventRepository;
        this.dailyLimit = dailyLimit;
    }

    /**
     * Counts today's requests and records a new one. Saved synchronously (not @Async) on purpose,
     * because the limit depends on it. Check-then-save is not atomic, so two simultaneous requests
     * can overshoot by one. Acceptable here; a production system would use Redis or a DB lock.
     */
    public void consume(Long userId) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        long used = eventRepository.countByUserIdAndEventTypeAndCreatedAtAfter(
                userId, UsageEventType.AI_REQUEST, startOfDay);
        if (used >= dailyLimit) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Daily AI limit reached (" + dailyLimit + " requests). Please try again tomorrow.");
        }
        eventRepository.save(new UsageEvent(userId, UsageEventType.AI_REQUEST, null));
    }
}