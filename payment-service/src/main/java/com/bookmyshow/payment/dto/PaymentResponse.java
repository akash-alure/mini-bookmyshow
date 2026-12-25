package com.bookmyshow.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long paymentId,
        String paymentReference,
        Long bookingId,
        BigDecimal amount,
        String paymentMethod,
        String status,
        String providerTransactionId,
        String refundTransactionId,
        String refundFailureReason,
        String bookingCancellationFailureReason,
        LocalDateTime createdAt
) {}