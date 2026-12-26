package com.example.Notification_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    public DefaultErrorHandler KafkaErrorHandler(
            KafkaTemplate<Object,Object> kafkaTemplate
    ){

        DeadLetterPublishingRecoverer recoverer=new DeadLetterPublishingRecoverer(kafkaTemplate);
        FixedBackOff fixedBackOff=new FixedBackOff(
                2000L,
                3L
        );
        return new DefaultErrorHandler(recoverer,fixedBackOff);
    }
}
