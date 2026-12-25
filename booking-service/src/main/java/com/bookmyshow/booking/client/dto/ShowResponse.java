package com.bookmyshow.booking.client.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ShowResponse(
        Long id,
        Long movieId,
        Long screenId,
        LocalDate showDate,
        LocalTime startTime,
        LocalTime endTime,
        String language,
        String format,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}