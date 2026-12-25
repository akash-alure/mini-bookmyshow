package com.bookmyshow.booking.dto;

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
    ) {
    }
}
/*
{
  "bookingId": 101,
  "bookingReference": "BMS-ABC123",
  "userId": "user-123",
  "showId": 1,
  "seats": [
    {
      "seatId": 10,
      "price": 250.00
    },
    {
      "seatId": 11,
      "price": 250.00
    }
  ],
  "totalAmount": 500.00,
  "status": "PENDING",
  "createdAt": "2026-12-15T12:30:00",
  "expiresAt": "2026-12-15T12:35:00"
}
*/