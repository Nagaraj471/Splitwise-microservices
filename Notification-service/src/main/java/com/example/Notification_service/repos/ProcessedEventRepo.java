package com.example.Notification_service.repos;

import com.example.Notification_service.entities.ProcessedEvent;
import com.example.Notification_service.enums.EventStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface ProcessedEventRepo extends JpaRepository<ProcessedEvent,Long> {


    boolean existsByEventId(String eventId);

    Optional<ProcessedEvent> findByEventId(String eventId);
    void deleteByEventId(String eventId);

    @Modifying
    @Transactional
    @Query("""
    UPDATE ProcessedEvent p
    SET p.processingStartedAt = :now,
        p.claimToken = :newToken
    WHERE p.eventId = :eventId
    AND p.eventStatus = :status
    AND p.processingStartedAt < :staleBefore
""")
    int reclaimStaleEvent(
            @Param("eventId") String eventId,
            @Param("status") EventStatus status,
            @Param("staleBefore") Instant staleBefore,
            @Param("now") Instant now,
            @Param("newToken") String newToken
    );

    @Modifying
    @Transactional
    @Query("""
    UPDATE ProcessedEvent p
    SET p.eventStatus = :processing,
        p.processingStartedAt = :now,
        p.processedAt = NULL,
        p.claimToken = :newToken
    WHERE p.eventId = :eventId
    AND p.eventStatus = :failed
""")
    int reclaimFailedEvent(
            @Param("eventId") String eventId,
            @Param("failed") EventStatus failed,
            @Param("processing") EventStatus processing,
            @Param("now") Instant now,
            @Param("newToken") String newToken
    );

    @Modifying
    @Transactional
    @Query("""
    UPDATE ProcessedEvent p
    SET p.eventStatus = :completed,
        p.processedAt = :now
    WHERE p.eventId = :eventId
    AND p.eventStatus = :processing
    AND p.claimToken = :claimToken
""")
    int markCompleted(
            @Param("eventId") String eventId,
            @Param("processing") EventStatus processing,
            @Param("completed") EventStatus completed,
            @Param("now") Instant now,
            @Param("claimToken") String claimToken
    );

    @Modifying
    @Transactional
    @Query("""
    UPDATE ProcessedEvent p
    SET p.eventStatus = :failed
    WHERE p.eventId = :eventId
    AND p.eventStatus = :processing
    AND p.claimToken = :claimToken
""")
    int markFailed(
            @Param("eventId") String eventId,
            @Param("processing") EventStatus processing,
            @Param("failed") EventStatus failed,
            @Param("claimToken") String claimToken
    );
}
