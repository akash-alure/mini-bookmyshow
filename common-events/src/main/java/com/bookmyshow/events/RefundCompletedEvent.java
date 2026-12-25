package com.bookmyshow.events;

import java.math.BigDecimal;
import java.time.Instant;

public record RefundCompletedEvent(
        String eventId,
        Long paymentId,
        String paymentReference,
        Long bookingId,
        String userId,
        BigDecimal amount,
        String refundTransactionId,
        Instant occurredAt
) {
}