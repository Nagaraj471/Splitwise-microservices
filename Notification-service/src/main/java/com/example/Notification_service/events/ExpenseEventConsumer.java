package com.example.Notification_service.events;

import com.example.Notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.example.Notification_service.dtos.*;
import org.springframework.stereotype.Service;
import org.springframework.kafka.annotation.KafkaListener;


@Service
@RequiredArgsConstructor
public class ExpenseEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics="expense-created")
    public void consumeExpenseCreated(ExpenseCreatedEvent event){
        notificationService.notify(event);
    }
}
