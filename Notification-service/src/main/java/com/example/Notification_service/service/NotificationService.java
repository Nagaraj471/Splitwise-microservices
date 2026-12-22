package com.example.Notification_service.service;

import com.example.Notification_service.clients.AuthClient;
import com.example.Notification_service.dtos.ExpenseCreatedEvent;
import com.example.Notification_service.dtos.UserMailResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final AuthClient authClient;
    private final EmailService emailService;
    public void notify(ExpenseCreatedEvent expenseCreatedEvent){
        List<Long> ids=expenseCreatedEvent.participantIds();
        for (Long userId:ids){
            UserMailResponse response=authClient.getUserMail(userId);
            String email=response.email();
            emailService.sendEmail(email,"A new expense created ","A new expense has been created. Expense ID: "
            +expenseCreatedEvent.expenseId());
        }
    }

}
