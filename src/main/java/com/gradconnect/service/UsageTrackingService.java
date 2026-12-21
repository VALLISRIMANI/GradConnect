package com.gradconnect.service;

import com.gradconnect.entity.UsageEvent;
import com.gradconnect.entity.UsageEventType;
import com.gradconnect.repository.UserRepository;
import com.gradconnect.repository.UsageEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Records what users do. Methods are @Async (run on a background thread) and never throw,
 * so tracking can never slow down or break a real request.
 * Note: @Async only works when another bean calls these methods (through Spring's proxy).
 */
@Service
public class UsageTrackingService {

    private static final Logger log = LoggerFactory.getLogger(UsageTrackingService.class);

    private final UsageEventRepository eventRepository;
    private final UserRepository userRepository;

    public UsageTrackingService(UsageEventRepository eventRepository, UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Async
    public void record(Long userId, UsageEventType type, Long referenceId) {
        save(userId, type, referenceId);
    }

    @Async
    public void recordByEmail(String email, UsageEventType type, Long referenceId) {
        try {
            userRepository.findByEmail(email).ifPresent(u -> save(u.getId(), type, referenceId));
        } catch (Exception e) {
            log.warn("Could not record usage event {}: {}", type, e.getMessage());
        }
    }

    private void save(Long userId, UsageEventType type, Long referenceId) {
        if (userId == null) return;
        try {
            eventRepository.save(new UsageEvent(userId, type, referenceId));
        } catch (Exception e) {
            log.warn("Could not record usage event {}: {}", type, e.getMessage());
        }
    }
}