package com.bookmyshow.booking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "seat_type_pricing",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_seat_type",
                        columnNames = "seat_type"
                )
        }
)
@Getter
@Setter
public class SeatTypePricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "seat_type", nullable = false, unique = true)
    private String seatType;

    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;
}
