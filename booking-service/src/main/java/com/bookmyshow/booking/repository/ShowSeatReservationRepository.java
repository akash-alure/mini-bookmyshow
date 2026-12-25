
package com.bookmyshow.booking.repository;

import com.bookmyshow.booking.entity.ShowSeatReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShowSeatReservationRepository
        extends JpaRepository<ShowSeatReservation, Long> {

    /*
    Understand these methods
        - findByBookingId() retrieves all seat reservations belonging to a booking.
        - existsByShowIdAndSeatId() checks whether a reservation record exists for a particular show and seat.
    */
    List<ShowSeatReservation> findByBookingId(Long bookingId);

    boolean existsByShowIdAndSeatId(Long showId, Long seatId);

    /*
    The flow will be:
        1. Find the reservation row for the show and seat using SELECT ... FOR UPDATE.
        2. If no row exists, insert a new HELD reservation.
        3. If the row is HELD and has not expired, reject the request.
        4. If the row is BOOKED, reject the request.
        5. If the row is expired or released, update it to HELD for the new booking.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT r FROM ShowSeatReservation r
    WHERE r.showId = :showId
      AND r.seatId = :seatId
    """)
    Optional<ShowSeatReservation> findByShowIdAndSeatIdForUpdate(
            @Param("showId") Long showId,
            @Param("seatId") Long seatId
    );

    /*
    This retrieves only the reservations belonging to a particular booking that are still
    in the specified status.
    For example, for booking ID 1, it will let us find all its HELD seats without modifying
    reservations that are already BOOKED or RELEASED.
     */
    List<ShowSeatReservation> findByBookingIdAndStatus(
            Long bookingId,
            ShowSeatReservation.ReservationStatus status
    );

    List<ShowSeatReservation> findByBookingIdAndStatusIn(
            Long bookingId,
            Collection<ShowSeatReservation.ReservationStatus> statuses
    );
}
