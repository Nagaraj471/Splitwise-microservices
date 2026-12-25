package com.example.Notification_service.entities;

import com.example.Notification_service.enums.EventStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;


@Entity
@Getter
@Setter
@Table(
        name = "processed_events",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_processed_event_id",
                        columnNames = "event_id"
                )
        }
)
public class ProcessedEvent {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id",nullable = false,unique = true,length = 36)
    private String eventId;


    @Column(name = "processed_at")
    private Instant processedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus eventStatus;

    @Column(name = "processing_started_at")
    private Instant processingStartedAt;

    @Column(name = "claim_token", length = 36)
    private String claimToken;

    public ProcessedEvent (){
    }

    public ProcessedEvent(String eventId,String claimToken) {
        this.eventId = eventId;
        this.claimToken = claimToken;
        this.eventStatus=EventStatus.PROCESSING;
        this.processedAt =null;
        this.processingStartedAt=Instant.now();
    }

}
