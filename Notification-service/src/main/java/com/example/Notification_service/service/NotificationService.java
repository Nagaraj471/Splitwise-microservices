package com.example.Notification_service.service;

import com.example.Notification_service.dtos.ExpenseCreatedEvent;
import com.example.Notification_service.events.ExpenseEventConsumer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    public void notify(ExpenseCreatedEvent expenseCreatedEvent){
        List<Long> ids=expenseCreatedEvent.participantIds();
        for (int i = 0; i < ids.size(); i++) {
            System.out.println(ids.get(i));
        }
    }

}
