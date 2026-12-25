
package com.example.Notification_service.events;

import com.example.Notification_service.dtos.ExpenseCreatedEvent;
import com.example.Notification_service.entities.ProcessedEvent;
import com.example.Notification_service.enums.EventStatus;
import com.example.Notification_service.repos.ProcessedEventRepo;
import com.example.Notification_service.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseEventConsumer {

    private final NotificationService notificationService;
    private final ProcessedEventRepo processedEventRepo;

    private static final Duration PROCESSING_TIMEOUT =
            Duration.ofMinutes(5);

    @KafkaListener(topics = "expense-created")
    public void consumeExpenseCreated(ExpenseCreatedEvent event) {

        String eventId = event.eventId().toString();

        String claimToken = UUID.randomUUID().toString();

        Instant now = Instant.now();

        log.info("Received expense event: {}", eventId);

        // STEP 1: Check whether this event already exists

        var existingEvent = processedEventRepo.findByEventId(eventId);

        if (existingEvent.isEmpty()) {

            // New event: try to claim it

            try {
                processedEventRepo.saveAndFlush(
                        new ProcessedEvent(eventId, claimToken)
                );

            } catch (DataIntegrityViolationException e) {

                log.error(
                        "Failed to claim event: {}",
                        eventId,
                        e
                );

                throw e;
            }

        } else {

            EventStatus status = existingEvent.get().getEventStatus();

            // STEP 2: Handle COMPLETED events

            if (status == EventStatus.COMPLETED) {

                log.info("Event already completed: {}", eventId);
                return;
            }

            // STEP 3: Handle PROCESSING events

            if (status == EventStatus.PROCESSING) {

                Instant staleBefore = now.minus(PROCESSING_TIMEOUT);

                int reclaimed = processedEventRepo.reclaimStaleEvent(
                        eventId,
                        EventStatus.PROCESSING,
                        staleBefore,
                        now,
                        claimToken
                );

                if (reclaimed == 0) {

                    log.info("Event is still being processed: {}", eventId);
                    return;
                }
            }

            // STEP 4: Handle FAILED events

            else if (status == EventStatus.FAILED) {

                int reclaimed = processedEventRepo.reclaimFailedEvent(
                        eventId,
                        EventStatus.FAILED,
                        EventStatus.PROCESSING,
                        now,
                        claimToken
                );

                if (reclaimed == 0) {

                    log.info("Could not reclaim failed event: {}", eventId);
                    return;
                }
            }
        }

        // STEP 5: Process notification

        try {

            notificationService.notify(event);

            // STEP 6: Mark event COMPLETED

            int updated = processedEventRepo.markCompleted(
                    eventId,
                    EventStatus.PROCESSING,
                    EventStatus.COMPLETED,
                    Instant.now(),
                    claimToken
            );

            if (updated == 0) {
                log.warn("Lost ownership before completing event: {}", eventId);
            } else {
                log.info("Event successfully completed: {}", eventId);
            }

        } catch (Exception e) {

            log.error("Notification failed for event: {}", eventId, e);

            // STEP 7: Mark event FAILED only if we still own it

            int updated = processedEventRepo.markFailed(
                    eventId,
                    EventStatus.PROCESSING,
                    EventStatus.FAILED,
                    claimToken
            );

            if (updated == 0) {
                log.warn("Could not mark event failed; ownership may have changed: {}", eventId);
            }

            throw e;
        }
    }
}
