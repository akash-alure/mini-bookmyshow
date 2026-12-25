package com.bookmyshow.booking.repository;

import com.bookmyshow.booking.entity.Booking;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingReference(String bookingReference);

    List<Booking> findByUserIdOrderByCreatedAtDesc(String userId);

    List<Booking> findByShowId(Long showId);

    /*
    It finds bookings that:
        - Have status PENDING.
        - Have an expiresAt timestamp earlier than the current time.
        For example, if the current time is 19:45, a pending booking expiring at 19:42
        will be selected.
     */
    List<Booking> findByStatusAndExpiresAtBefore(
            Booking.Status status,
            LocalDateTime time
    );

    /*
    Why do we need this?
    Imagine two operations happening simultaneously:
    - Payment Service tries to confirm Booking 5.
    - Expiration Scheduler tries to expire Booking 5.
    Without locking, both could read PENDING and update the record independently.
    With PESSIMISTIC_WRITE, the database locks the booking row until the transaction completes.
    The second operation must wait and then evaluate the updated status.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT b FROM Booking b
    WHERE b.id = :bookingId
    """)
    Optional<Booking> findByIdForUpdate(
            @Param("bookingId") Long bookingId
    );
}