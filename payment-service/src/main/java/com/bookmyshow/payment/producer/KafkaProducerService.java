package com.bookmyshow.payment.producer;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
/*
Why are we creating this class?
- KafkaTemplate is Spring Kafka's API for sending messages.
- topic identifies where the event should go.
- key helps Kafka determine the partition for the message.
- event is the Java object serialized as JSON.
- whenComplete lets us observe whether publishing succeeded or failed.
 */
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CompletableFuture<SendResult<String, Object>> publishEvent(
            String topic,
            String key,
            Object event) {

        return kafkaTemplate.send(topic, key, event);
    }
}