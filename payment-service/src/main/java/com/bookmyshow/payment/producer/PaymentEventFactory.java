package com.bookmyshow.payment.producer;

import com.bookmyshow.events.PaymentSuccessEvent;
import com.bookmyshow.events.PaymentFailedEvent;
import com.bookmyshow.payment.entity.Payment;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class PaymentEventFactory {

    public PaymentSuccessEvent success(Payment payment) {
        return new PaymentSuccessEvent(
                UUID.randomUUID().toString(),
                payment.getId(),
                payment.getPaymentReference(),
                payment.getBookingId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getPaymentMethod().name(),
                payment.getProviderTransactionId(),
                Instant.now()
        );
    }

    public PaymentFailedEvent failed(Payment payment) {
        return new PaymentFailedEvent(
                UUID.randomUUID().toString(),
                payment.getId(),
                payment.getPaymentReference(),
                payment.getBookingId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getPaymentMethod().name(),
                payment.getFailureReason(),
                Instant.now()
        );
    }
}