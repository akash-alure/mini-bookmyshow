package com.bookmyshow.booking.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PaymentEventConsumer {

    @KafkaListener(
            topics = "payment-success",
            groupId = "booking-service-group"
    )
    public void consumePaymentSuccess(Map<String, Object> event) {

        System.out.println("Payment success event received!");
        System.out.println("Event details: " + event);
    }

    @KafkaListener(
            topics = "payment-failed",
            groupId = "booking-service-group"
    )
    public void consumePaymentFailed(Map<String, Object> event) {

        System.out.println("Payment failed event received!");
        System.out.println("Event details: " + event);
    }
}