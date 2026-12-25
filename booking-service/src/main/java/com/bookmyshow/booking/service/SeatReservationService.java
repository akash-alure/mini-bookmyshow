
package com.bookmyshow.booking.service;

import com.bookmyshow.booking.entity.ShowSeatReservation;
import com.bookmyshow.booking.exception.SeatAlreadyReservedException;
import com.bookmyshow.booking.repository.ShowSeatReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatReservationService {

    private final ShowSeatReservationRepository reservationRepository;

    @Transactional
    public void reserveSeat(
            Long showId,
            Long seatId,
            Long bookingId,
            LocalDateTime expiresAt) {

        LocalDateTime now = LocalDateTime.now();

        var existingReservation = reservationRepository
                .findByShowIdAndSeatIdForUpdate(showId, seatId);

        if (existingReservation.isPresent()) {

            ShowSeatReservation reservation = existingReservation.get();

            if (reservation.getStatus()
                    == ShowSeatReservation.ReservationStatus.BOOKED) {
                throw new SeatAlreadyReservedException(
                        "Seat is already booked: " + seatId);
            }

            if (reservation.getStatus()
                    == ShowSeatReservation.ReservationStatus.HELD
                    && reservation.getExpiresAt().isAfter(now)) {
                throw new SeatAlreadyReservedException(
                        "Seat is currently held by another booking: " + seatId);
            }

            // Reuse an expired or released reservation row
            reservation.setBookingId(bookingId);
            reservation.setStatus(
                    ShowSeatReservation.ReservationStatus.HELD
            );
            reservation.setExpiresAt(expiresAt);

            reservationRepository.save(reservation);

        } else {

            ShowSeatReservation reservation = new ShowSeatReservation();
            reservation.setShowId(showId);
            reservation.setSeatId(seatId);
            reservation.setBookingId(bookingId);
            reservation.setStatus(
                    ShowSeatReservation.ReservationStatus.HELD
            );
            reservation.setExpiresAt(expiresAt);

            reservationRepository.save(reservation);
        }
    }

    /*
    How does this work?
    Because reserveSeats() is transactional, all repository operations participate in the same transaction.
    Situation	            Result
    All 3 seats available	All 3 reserved
    Seat 1 unavailable	    Nothing reserved
    Seat 3 unavailable  	Reservations for seats 1 and 2 roll back
     */
    @Transactional
    public void reserveSeats(
            Long showId,
            List<Long> seatIds,
            Long bookingId,
            LocalDateTime expiresAt) {

        for (Long seatId : seatIds) {
            reserveSeat(showId, seatId, bookingId, expiresAt);
        }
    }



    @Transactional
    public void releaseSeats(Long bookingId) {

        List<ShowSeatReservation> reservations =
                reservationRepository.findByBookingIdAndStatusIn(
                        bookingId,
                        List.of(
                                ShowSeatReservation.ReservationStatus.HELD,
                                ShowSeatReservation.ReservationStatus.BOOKED
                        )
                );

        reservations.forEach(reservation ->
                reservation.setStatus(
                        ShowSeatReservation.ReservationStatus.RELEASED
                )
        );
    }
}
