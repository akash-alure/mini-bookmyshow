
package com.bookmyshow.theatre.dto;

import com.bookmyshow.theatre.entity.Seat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateSeatRequest {

    @NotBlank
    @Size(max = 5)
    private String seatRow;

    @NotNull
    @Min(1)
    private Integer seatNumber;

    @NotNull
    private Seat.SeatType seatType;
}