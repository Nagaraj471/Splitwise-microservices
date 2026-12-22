package com.example.Notification_service.clients;


import com.example.Notification_service.dtos.UserMailResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "AUTHSERVICE")
public interface AuthClient {


    @GetMapping("/internal/users/{userId}/email")
    UserMailResponse getUserMail(@PathVariable("userId") Long id);
}
