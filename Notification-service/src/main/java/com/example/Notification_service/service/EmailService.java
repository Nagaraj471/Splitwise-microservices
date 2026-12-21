package com.example.Notification_service.service;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender javaMailSender;

    public void sendEmail(String emailAddress,String subject,String messageBody){

        SimpleMailMessage simpleMailMessage=new SimpleMailMessage();
        simpleMailMessage.setSubject(subject);
        simpleMailMessage.setFrom("nkb@gmail.com");
        simpleMailMessage.setTo(emailAddress);
        simpleMailMessage.setText(messageBody);
        javaMailSender.send(simpleMailMessage);
    }
}
