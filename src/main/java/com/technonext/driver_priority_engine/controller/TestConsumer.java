package com.technonext.driver_priority_engine.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.driver_priority_engine.model.dto.DpeRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TestConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${spring.kafka.topics.test-topic}", groupId = "${spring.kafka.consumer.group-id}:${spring.kafka.topics.test-topic}")
    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 5000, multiplier = 2),
            exclude = IllegalArgumentException.class,
            dltTopicSuffix = "-dlq"
    )
    public void listen(String message, Acknowledgment acknowledgment) {
        try {
            DpeRequest dpeRequest = objectMapper.readValue(message, DpeRequest.class);
//            if (dpeRequest.getClientTripRequestId().equals("123"))
//            {
//                throw new IllegalArgumentException("Test Exception");
//            }
            log.info("Received message: {}", objectMapper.writeValueAsString(dpeRequest));

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        log.info("Received message: {}", message);
    }
}
