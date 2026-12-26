package com.example.Notification_service.service;

import com.example.Notification_service.dtos.ExpenseCreatedEvent;
import com.example.Notification_service.entities.DltEvent;
import com.example.Notification_service.repos.DltEventRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class KafkaReplayService {
        private final KafkaTemplate<Object,Object> kafkaTemplate;
        private final ObjectMapper objectMapper;
        private static final String TOPIC="expense-created";
    private final DltEventRepo dltEventRepo;
        public CompletableFuture<SendResult<Object, Object>> replay(String eventId){

            DltEvent dltEvent=dltEventRepo.findById(eventId)
                    .orElseThrow(() ->
                            new RuntimeException("DLT event not found: " + eventId));
          try{
              ExpenseCreatedEvent event=objectMapper.readValue(
                      dltEvent.getPayload(),
                      ExpenseCreatedEvent.class
              );
              return kafkaTemplate.send(TOPIC, event)
                      .thenApply(result -> {
                          dltEvent.setReplayCount(dltEvent.getReplayCount() + 1);
                          dltEventRepo.save(dltEvent);
                          return result;
                      });

          }catch (Exception e) {
              throw new RuntimeException("Failed to replay event: " + eventId, e);
          }
        }

}
