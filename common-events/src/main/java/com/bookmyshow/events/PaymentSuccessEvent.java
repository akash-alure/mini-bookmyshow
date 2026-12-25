package com.bookmyshow.events;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentSuccessEvent(
        String eventId,
        Long paymentId,
        String paymentReference,
        Long bookingId,
        String userId,
        BigDecimal amount,
        String paymentMethod,
        String providerTransactionId,
        Instant occurredAt
) {
}