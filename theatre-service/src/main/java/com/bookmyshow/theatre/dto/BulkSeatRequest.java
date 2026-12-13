
package com.bookmyshow.theatre.dto;

import com.bookmyshow.theatre.entity.Seat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BulkSeatRequest {

    @NotNull
    @Min(1)
    private Integer numberOfRows;

    @NotNull
    @Min(1)
    private Integer seatsPerRow;

    @NotNull
    @Size(min = 1)
    private List<RowSeatType> rowSeatTypes;

    @Getter
    @Setter
    public static class RowSeatType {

        @NotNull
        private Seat.SeatType seatType;

        @NotNull
        @Min(1)
        private Integer fromRow;

        @NotNull
        @Min(1)
        private Integer toRow;
    }
}
/*
{
  "numberOfRows": 10,
  "seatsPerRow": 15,
  "rowSeatTypes": [
    {
      "fromRow": 1,
      "toRow": 6,
      "seatType": "REGULAR"
    },
    {
      "fromRow": 7,
      "toRow": 8,
      "seatType": "PREMIUM"
    },
    {
      "fromRow": 9,
      "toRow": 10,
      "seatType": "RECLINER"
    }
  ]
}
*/