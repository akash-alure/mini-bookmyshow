package com.bookmyshow.booking.service;

import com.bookmyshow.booking.entity.Booking;
import com.bookmyshow.booking.entity.ShowSeatReservation;
import com.bookmyshow.booking.repository.BookingRepository;
import com.bookmyshow.booking.repository.ShowSeatReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/*
For every expired pending booking:
    1. Find bookings whose expiry time has passed.
    2. Change booking status from PENDING to EXPIRED.
    3. Find its seat reservations with status HELD.
    4. Change those reservations to EXPIRED.
    5. Commit all changes in one transaction.
 */
@Service
@RequiredArgsConstructor
public class BookingExpirationService {

    private final BookingRepository bookingRepository;
    private final ShowSeatReservationRepository reservationRepository;

    @Transactional
    public void expirePendingBookings() {

        LocalDateTime now = LocalDateTime.now();

        List<Booking> expiredBookings =
                bookingRepository.findByStatusAndExpiresAtBefore(
                        Booking.Status.PENDING,
                        now
                );

        for (Booking booking : expiredBookings) {

            booking.setStatus(Booking.Status.EXPIRED);

            List<ShowSeatReservation> reservations =
                    reservationRepository.findByBookingIdAndStatus(
                            booking.getId(),
                            ShowSeatReservation.ReservationStatus.HELD
                    );

            for (ShowSeatReservation reservation : reservations) {
                reservation.setStatus(
                        ShowSeatReservation.ReservationStatus.EXPIRED
                );
            }
        }

        System.out.println(
                "Expired bookings processed: " + expiredBookings.size()
        );
    }
}