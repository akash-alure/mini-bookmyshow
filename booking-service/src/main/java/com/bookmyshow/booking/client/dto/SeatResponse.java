package com.bookmyshow.booking.client.dto;

import java.time.LocalDateTime;

public record SeatResponse(
        Long id,
        String seatRow,
        Integer seatNumber,
        String seatType,
        String status,
        Long screenId,
        LocalDateTime createdAt
) {}