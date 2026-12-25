
package com.bookmyshow.booking.consumer;

import com.bookmyshow.booking.service.PaymentEventProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final PaymentEventProcessingService eventProcessingService;

    @KafkaListener(topics = "payment-success", groupId = "booking-service-group")
    public void consumePaymentSuccess(Map<String, Object> event) {
        eventProcessingService.processEvent(event, "PAYMENT_SUCCESS");
    }

    @KafkaListener(topics = "payment-failed", groupId = "booking-service-group")
    public void consumePaymentFailed(Map<String, Object> event) {
        eventProcessingService.processEvent(event, "PAYMENT_FAILED");
    }

    @KafkaListener(topics = "refund-completed", groupId = "booking-service-group")
    public void consumeRefundCompleted(Map<String, Object> event) {
        eventProcessingService.processEvent(event, "REFUND_COMPLETED");
    }
}
