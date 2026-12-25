package com.bookmyshow.events;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentFailedEvent(
        String eventId,
        Long paymentId,
        String paymentReference,
        Long bookingId,
        String userId,
        BigDecimal amount,
        String paymentMethod,
        String failureReason,
        Instant occurredAt
) {
}