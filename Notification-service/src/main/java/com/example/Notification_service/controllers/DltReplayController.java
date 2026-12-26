package com.example.Notification_service.controllers;

import com.example.Notification_service.dtos.ExpenseCreatedEvent;
import com.example.Notification_service.service.KafkaReplayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.support.SendResult;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/admin/dlt")
@RequiredArgsConstructor
public class DltReplayController {

    private final KafkaReplayService kafkaReplayService;

    @PostMapping("/replay/{eventId}")
    public CompletableFuture<ResponseEntity<String>> replay(
            @PathVariable String eventId) {

        return kafkaReplayService.replay(eventId)
                .thenApply(result ->
                        ResponseEntity.ok(
                                "Event successfully replayed: "
                                        + eventId
                        )
                );
    }
}