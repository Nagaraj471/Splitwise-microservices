package EXPENSE_SERVICE.expense_service.events;

import EXPENSE_SERVICE.expense_service.dtos.ExpenseCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExpenseEventProducer {
    private final KafkaTemplate<String, ExpenseCreatedEvent> kafkaTemplate;
    private static final String TOPIC="expense-created";
    public void publishExpenseCreated(ExpenseCreatedEvent expenseCreatedEvent){
        kafkaTemplate.send(TOPIC,expenseCreatedEvent.eventId().toString(),expenseCreatedEvent);
    }
}
