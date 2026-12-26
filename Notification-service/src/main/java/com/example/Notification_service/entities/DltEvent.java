package com.example.Notification_service.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "dlt_events")
@Getter
@Setter
public class DltEvent {

    @Id
    private String eventId;

    @Column(columnDefinition = "JSON", nullable = false)
    private String payload;

    private Instant receivedAt;

    private int replayCount;
}