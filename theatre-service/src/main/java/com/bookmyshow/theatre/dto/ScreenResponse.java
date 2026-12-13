
package com.bookmyshow.theatre.dto;

import com.bookmyshow.theatre.entity.Screen;

import java.time.LocalDateTime;

public record ScreenResponse(
        Long id,
        String name,
        String screenType,
        Integer totalSeats,
        Screen.Status status,
        Long theatreId,
        LocalDateTime createdAt
) {
}