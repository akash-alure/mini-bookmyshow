package com.bookmyshow.payment.client.dto;

public record GatewayPaymentResult(
        String transactionId,
        boolean successful,
        String message
) {
}