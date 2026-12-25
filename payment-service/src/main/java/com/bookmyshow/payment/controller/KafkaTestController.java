package com.bookmyshow.payment.controller;

import com.bookmyshow.payment.dto.KafkaTestEvent;
import com.bookmyshow.payment.producer.KafkaProducerService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/kafka")
public class KafkaTestController {

    private final KafkaProducerService kafkaProducerService;

    public KafkaTestController(KafkaProducerService kafkaProducerService) {
        this.kafkaProducerService = kafkaProducerService;
    }

    @PostMapping("/test")
    public Map<String, String> publishTestEvent() {

        KafkaTestEvent event = new KafkaTestEvent(
                "Hello from Payment Service",
                "PAYMENT-SERVICE",
                Instant.now().toString()
        );

        kafkaProducerService.publishEvent(
                "payment-success",
                "test-payment-1",
                event
        );

        return Map.of("message", "Test event submitted to Kafka");
    }
}