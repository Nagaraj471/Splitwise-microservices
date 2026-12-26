package com.example.Notification_service.events;

import com.example.Notification_service.dtos.ExpenseCreatedEvent;
import com.example.Notification_service.entities.DltEvent;
import com.example.Notification_service.repos.DltEventRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class DltArchiveConsumer {
    private final DltEventRepo dltEventRepo;
    private final ObjectMapper objectMapper;


    @KafkaListener(
            topics = "expense-created-dlt",
            groupId = "dlt-archive-service",
            properties = "auto.offset.reset=earliest"
    )
    public void archive(ExpenseCreatedEvent expenseCreatedEvent){
            String eventId=expenseCreatedEvent.eventId().toString();
            if (dltEventRepo.existsById(eventId)){
                log.info("event already archived : {}",eventId);
                return;
            }

            String payload=objectMapper.writeValueAsString(expenseCreatedEvent);
        DltEvent dltEvent = new DltEvent();
        dltEvent.setEventId(eventId);
        dltEvent.setPayload(payload);
        dltEvent.setReceivedAt(Instant.now());
        dltEvent.setReplayCount(0);

        dltEventRepo.save(dltEvent);

        log.info("Failed event archived successfully: {}", eventId);
    }
}
