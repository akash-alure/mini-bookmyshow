
package com.bookmyshow.booking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "show_pricing",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_show_seat_type",
                        columnNames = {"show_id", "seat_type"}
                )
        },
        indexes = {
                @Index(name = "idx_show_pricing_show", columnList = "show_id")
        }
)
@Getter
@Setter
public class ShowPricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "show_id", nullable = false)
    private Long showId;

    @Column(name = "seat_type", nullable = false)
    private String seatType;

    @Column(name = "price_adjustment", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal priceAdjustment;
}
/*
Understand the design
    - showId: Identifies the show. It is a scalar ID because the Show belongs to Theatre Service.
    - seatType: REGULAR, PREMIUM or RECLINER.
    - priceAdjustment: Additional amount applied to the base seat price.
    - Unique constraint: Prevents duplicate pricing entries for the same show and seat type.
*/