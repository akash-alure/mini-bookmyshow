
package com.bookmyshow.theatre.dto;

import com.bookmyshow.theatre.entity.Show;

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
        Show.Status status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}