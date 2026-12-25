
package com.bookmyshow.booking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "booking_seats",
        indexes = {
                @Index(name = "idx_booking_seat_booking", columnList = "booking_id"),
                @Index(name = "idx_booking_seat_id", columnList = "seat_id")
        }
)
@Getter
@Setter
public class BookingSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "seat_id", nullable = false)
    private Long seatId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
}
    /*
    - booking_id is a foreign key to the Booking table.
    - seat_id is a scalar ID from Theatre Service.
    - price stores the price at booking time, so later price changes won't alter historical bookings.
    */