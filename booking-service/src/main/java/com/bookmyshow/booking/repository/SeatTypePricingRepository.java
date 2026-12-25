package com.bookmyshow.booking.repository;

import com.bookmyshow.booking.entity.SeatTypePricing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SeatTypePricingRepository
        extends JpaRepository<SeatTypePricing, Long> {

    //- findBySeatType() retrieves the base price.
    Optional<SeatTypePricing> findBySeatType(String seatType);
}