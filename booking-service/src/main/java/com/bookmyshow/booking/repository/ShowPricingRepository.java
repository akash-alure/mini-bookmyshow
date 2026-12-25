package com.bookmyshow.booking.repository;

import com.bookmyshow.booking.entity.ShowPricing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShowPricingRepository
        extends JpaRepository<ShowPricing, Long> {

    Optional<ShowPricing> findByShowIdAndSeatType(
            Long showId,
            String seatType
    );

    List<ShowPricing> findByShowId(Long showId);
}
/*
Why these methods?
    - findByShowIdAndSeatType() retrieves the adjustment for a particular show and seat type.
    - findByShowId() retrieves all pricing rules for a show.
*/