
package com.bookmyshow.theatre.dto;

import com.bookmyshow.theatre.entity.Seat;
import java.time.LocalDateTime;

public record SeatResponse(
        Long id,
        String seatRow,
        Integer seatNumber,
        Seat.SeatType seatType,
        Seat.Status status,
        Long screenId,
        LocalDateTime createdAt
) {}