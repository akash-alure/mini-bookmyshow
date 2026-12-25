package com.bookmyshow.booking.util;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class BookingReferenceGenerator {
    // BMS-A81F29C4D712
    public String generate() {
        return "BMS-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();
    }
}