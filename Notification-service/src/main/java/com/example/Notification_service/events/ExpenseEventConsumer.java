package com.example.Notification_service.events;

import com.example.Notification_service.dtos.ExpenseCreatedEvent;
import com.example.Notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "expense-created")
    public void consumeExpenseCreated(ExpenseCreatedEvent event) {

        log.info("Received expense event: {}", event);

        try {
            notificationService.notify(event);
            log.info("Notification processing completed for expense: {}",
                    event.expenseId());
        } catch (Exception e) {
            log.error("Notification processing failed for expense: {}",
                    event.expenseId(), e);
            throw e;
        }
    }
}
