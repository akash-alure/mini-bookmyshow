
package com.bookmyshow.payment.service;

import com.bookmyshow.payment.entity.OutboxEvent;
import com.bookmyshow.payment.entity.OutboxEvent.OutboxStatus;
import com.bookmyshow.payment.producer.KafkaProducerService;
import com.bookmyshow.payment.repository.OutboxEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
/*
How this works:
1. Every 5 seconds, the scheduler fetches up to 100 PENDING events.
2. It converts each stored JSON payload into a JSON object.
3. It publishes the event to its configured Kafka topic.
4. It waits up to 10 seconds for Kafka acknowledgement.
5. On success, it marks the event PUBLISHED.
6. On failure, it increments retryCount, records the error, and leaves the event PENDING for another attempt.
 */
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaProducerService kafkaProducerService;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelayString = "${outbox.publisher.fixed-delay:5000}")
    public void publishPendingEvents() {

        List<OutboxEvent> pendingEvents =
                outboxEventRepository.findTop100ByStatusOrderByCreatedAtAsc(
                        OutboxStatus.PENDING
                );

        for (OutboxEvent outboxEvent : pendingEvents) {
            publishEvent(outboxEvent);
        }
    }

    private void publishEvent(OutboxEvent outboxEvent) {

        try {
            // Convert stored JSON string back into a JSON object.
            Object payload = objectMapper.readTree(outboxEvent.getPayload());

            // Wait for Kafka acknowledgement.
            kafkaProducerService.publishEvent(
                    outboxEvent.getTopic(),
                    outboxEvent.getMessageKey(),
                    payload
            ).get(10, TimeUnit.SECONDS);

            // Mark as published only after successful acknowledgement.
            outboxEvent.setStatus(OutboxStatus.PUBLISHED);
            outboxEvent.setPublishedAt(
                    java.time.LocalDateTime.now()
            );
            outboxEvent.setLastError(null);

            outboxEventRepository.save(outboxEvent);

            System.out.println(
                    "Outbox event published: " + outboxEvent.getEventId()
            );

        } catch (Exception exception) {

            outboxEvent.setRetryCount(outboxEvent.getRetryCount() + 1);
            outboxEvent.setLastError(exception.getMessage());

            outboxEventRepository.save(outboxEvent);

            System.err.println(
                    "Outbox publishing failed for event "
                            + outboxEvent.getEventId()
                            + ": "
                            + exception.getMessage()
            );
        }
    }
}
