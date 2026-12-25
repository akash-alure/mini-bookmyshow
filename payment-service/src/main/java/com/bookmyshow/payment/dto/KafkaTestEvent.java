package com.bookmyshow.payment.dto;

public record KafkaTestEvent(
        String message,
        String service,
        String timestamp
) {
}
