package com.gradconnect.repository;

import com.gradconnect.entity.UsageEvent;
import com.gradconnect.entity.UsageEventType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface UsageEventRepository extends JpaRepository<UsageEvent, Long> {

    @Query("select count(distinct e.referenceId) from UsageEvent e where e.userId = :userId and e.eventType = :type")
    long countDistinctReferences(@Param("userId") Long userId, @Param("type") UsageEventType type);

    @Query("select e.eventType, count(e) from UsageEvent e where e.createdAt >= :since group by e.eventType")
    List<Object[]> countByType(@Param("since") LocalDateTime since);

    @Query("select e.referenceId, count(e) from UsageEvent e " +
           "where e.eventType = :type and e.createdAt >= :since and e.referenceId is not null " +
           "group by e.referenceId order by count(e) desc")
    List<Object[]> topReferences(@Param("type") UsageEventType type,
                                 @Param("since") LocalDateTime since, Pageable pageable);

    @Query("select count(distinct e.userId) from UsageEvent e where e.createdAt >= :since")
    long countActiveUsersSince(@Param("since") LocalDateTime since);

    // Native SQL because DATE() grouping is simplest in plain MySQL.
    @Query(value = "SELECT DATE(created_at) AS day, COUNT(DISTINCT user_id) AS users " +
                   "FROM usage_events WHERE created_at >= :since " +
                   "GROUP BY DATE(created_at) ORDER BY day", nativeQuery = true)
    List<Object[]> dailyActiveUsers(@Param("since") LocalDateTime since);
    
    long countByUserIdAndEventTypeAndCreatedAtAfter(Long userId, UsageEventType eventType,
            java.time.LocalDateTime since);
}