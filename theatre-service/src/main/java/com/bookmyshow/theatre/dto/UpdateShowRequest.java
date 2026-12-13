
package com.bookmyshow.theatre.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalTime;

public record UpdateShowRequest(

        @NotNull
        @Positive
        Long movieId,

        @NotNull
        @FutureOrPresent
        LocalDate showDate,

        @NotNull
        LocalTime startTime,

        @NotNull
        LocalTime endTime,

        @NotBlank
        String language,

        @NotBlank
        String format

) {}