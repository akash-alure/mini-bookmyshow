
package com.bookmyshow.payment.service;

import com.bookmyshow.payment.entity.OutboxEvent;
import com.bookmyshow.payment.repository.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public void saveEvent(
            String eventId,
            String aggregateType,
            String aggregateId,
            String eventType,
            String topic,
            String messageKey,
            Object event
    ) {

        try {
            /*
            Why use ObjectMapper?
            Your Kafka event is a Java record. ObjectMapper converts it into JSON and stores that JSON in MySQL.
             */
            String payload = objectMapper.writeValueAsString(event);

            OutboxEvent outboxEvent = new OutboxEvent();

            outboxEvent.setEventId(eventId);
            outboxEvent.setAggregateType(aggregateType);
            outboxEvent.setAggregateId(aggregateId);
            outboxEvent.setEventType(eventType);
            outboxEvent.setTopic(topic);
            outboxEvent.setMessageKey(messageKey);
            outboxEvent.setPayload(payload);

            outboxEventRepository.save(outboxEvent);

        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Failed to serialize outbox event", exception);
        }
    }
}
