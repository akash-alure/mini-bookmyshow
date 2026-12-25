
package com.bookmyshow.booking.service;

import com.bookmyshow.booking.entity.SeatTypePricing;
import com.bookmyshow.booking.entity.ShowPricing;
import com.bookmyshow.booking.repository.SeatTypePricingRepository;
import com.bookmyshow.booking.repository.ShowPricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PricingService {

    private final SeatTypePricingRepository seatTypePricingRepository;
    private final ShowPricingRepository showPricingRepository;

    public BigDecimal calculateSeatPrice(
            Long showId,
            String seatType) {

        SeatTypePricing basePricing = seatTypePricingRepository
                .findBySeatType(seatType)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Base pricing not configured for seat type: " + seatType
                ));

        ShowPricing showPricing = showPricingRepository
                .findByShowIdAndSeatType(showId, seatType)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Show pricing not configured for show: " + showId
                                + ", seat type: " + seatType
                ));

        return basePricing.getBasePrice()
                .add(showPricing.getPriceAdjustment());
    }
}
