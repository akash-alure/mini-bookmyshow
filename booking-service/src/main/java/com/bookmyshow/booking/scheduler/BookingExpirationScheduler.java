package com.bookmyshow.booking.scheduler;

import com.bookmyshow.booking.service.BookingExpirationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookingExpirationScheduler {

    private final BookingExpirationService bookingExpirationService;

    /*
    - Runs every 30 seconds.
    - Checks for bookings whose expiry time has passed.
    - Expires pending bookings and releases their held seats.
    - Continues running automatically while the application is running.
     */
    @Scheduled(fixedRate = 30000)
    public void expireBookings() {
        bookingExpirationService.expirePendingBookings();
    }
}