
package com.bookmyshow.theatre.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateScreenRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    private String screenType;

    @NotNull
    @Min(1)
    private Integer totalSeats;
}