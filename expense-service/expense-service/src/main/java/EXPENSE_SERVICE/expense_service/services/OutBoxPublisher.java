package EXPENSE_SERVICE.expense_service.services;

import EXPENSE_SERVICE.expense_service.dtos.ExpenseCreatedEvent;
import EXPENSE_SERVICE.expense_service.entities.OutboxEvent;
import EXPENSE_SERVICE.expense_service.enums.Status;
import EXPENSE_SERVICE.expense_service.repos.OutBoxEventRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutBoxPublisher {
        private final OutBoxEventRepo outBoxEventRepo;
        private final ObjectMapper objectMapper;
        private final KafkaTemplate<String, ExpenseCreatedEvent> kafkaTemplate;
        private final static String TOPIC="expense-created";

        @Scheduled(fixedDelay = 5000)
        public void publishPendingEvents(){
            Pageable pageable= PageRequest.of(0,10, Sort.by("createdAt").ascending());
            List<OutboxEvent> pendingEvents=outBoxEventRepo.findByStatus(Status.PENDING,pageable)
                    .getContent();
            log.info("Found {} pending events", pendingEvents.size());
            for (OutboxEvent event:pendingEvents){
                try{
                ExpenseCreatedEvent eventPayload=objectMapper.readValue(event.getPayload(),
                        ExpenseCreatedEvent.class);

                    kafkaTemplate.send(TOPIC,
                            event.getEventId().toString(),
                            eventPayload
                    ).get(10, TimeUnit.SECONDS);
                    event.setStatus(Status.PUBLISHED);
                    event.setPublishedAt(Instant.now());
                    outBoxEventRepo.save(event);
                    log.info(
                            "Event {} published successfully",
                            event.getEventId()
                    );
                } catch(Exception e) {

                    log.error(
                            "Failed to publish event {}",
                            event.getEventId(),
                            e
                    );
                }
            }
        }

}
