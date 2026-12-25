
package com.bookmyshow.booking.config;

import com.bookmyshow.booking.entity.SeatTypePricing;
import com.bookmyshow.booking.repository.SeatTypePricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class PricingDataInitializer {

    private final SeatTypePricingRepository pricingRepository;

    @Bean
    public CommandLineRunner initializePricing() {
        return args -> {

            List<SeatTypePricing> defaultPrices = List.of(
                    createPricing("REGULAR", "150.00"),
                    createPricing("PREMIUM", "250.00"),
                    createPricing("RECLINER", "400.00")
            );

            for (SeatTypePricing pricing : defaultPrices) {
                pricingRepository.findBySeatType(pricing.getSeatType())
                        .orElseGet(() -> pricingRepository.save(pricing));
            }
        };
    }

    private SeatTypePricing createPricing(
            String seatType,
            String price) {

        SeatTypePricing pricing = new SeatTypePricing();
        pricing.setSeatType(seatType);
        pricing.setBasePrice(new BigDecimal(price));

        return pricing;
    }
}
