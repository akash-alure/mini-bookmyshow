package com.bookmyshow.movie.dto;

import java.time.LocalDate;

public record MovieResponse(
        Long id,
        String title,
        String genre,
        String language,
        Integer durationMinutes,
        LocalDate releaseDate,
        String description
) {}