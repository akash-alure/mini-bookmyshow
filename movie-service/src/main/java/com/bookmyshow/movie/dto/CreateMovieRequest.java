package com.bookmyshow.movie.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CreateMovieRequest(

        @NotBlank
        String title,

        @NotBlank
        String genre,

        @NotBlank
        String language,

        @NotNull
        @Positive
        Integer durationMinutes,

        LocalDate releaseDate,

        String description
) {}