package com.bookmyshow.payment.client.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(
        Long bookingId,
        String bookingReference,
        String userId,
        Long showId,
        List<BookingSeatResponse> seats,
        BigDecimal totalAmount,
        String status,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {
    public record BookingSeatResponse(
            Long seatId,
            BigDecimal price
    ) {}
}