package com.bookmyshow.booking.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CreateBookingRequest(

        @NotNull(message = "Show ID is required")
        @Positive(message = "Show ID must be positive")
        Long showId,

        @NotEmpty(message = "At least one seat must be selected")
        List<
                @NotNull(message = "Seat ID cannot be null")
                @Positive(message = "Seat ID must be positive")
                        Long
                > seatIds

) {
}
/*
{
  "showId": 1,
  "seatIds": [10, 11, 12]
}
*/