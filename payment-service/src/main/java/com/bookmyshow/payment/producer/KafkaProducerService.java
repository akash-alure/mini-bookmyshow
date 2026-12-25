package com.bookmyshow.payment.producer;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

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

    public void publishEvent(String topic, String key, Object event) {

        kafkaTemplate.send(topic, key, event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        System.err.println(
                                "Kafka event publishing failed: "
                                        + exception.getMessage()
                        );
                    } else {
                        System.out.println(
                                "Kafka event published successfully. Topic: "
                                        + result.getRecordMetadata().topic()
                                        + ", Partition: "
                                        + result.getRecordMetadata().partition()
                        );
                    }
                });
    }
}