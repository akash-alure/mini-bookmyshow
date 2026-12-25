package com.bookmyshow.booking.service;

import com.bookmyshow.booking.client.SeatClient;
import com.bookmyshow.booking.client.ShowClient;
import com.bookmyshow.booking.client.dto.SeatResponse;
import com.bookmyshow.booking.client.dto.ShowResponse;
import com.bookmyshow.booking.dto.BookingResponse;
import com.bookmyshow.booking.dto.CreateBookingRequest;
import com.bookmyshow.booking.entity.Booking;
import com.bookmyshow.booking.entity.BookingSeat;
import com.bookmyshow.booking.entity.ShowSeatReservation;
import com.bookmyshow.booking.mapper.BookingMapper;
import com.bookmyshow.booking.repository.BookingRepository;
import com.bookmyshow.booking.repository.BookingSeatRepository;

import com.bookmyshow.booking.repository.ShowSeatReservationRepository;
import com.bookmyshow.booking.service.PricingService;

import com.bookmyshow.booking.util.BookingReferenceGenerator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/*
Why are we starting with this structure?
- @Service: Marks this class as the business logic layer.
- @RequiredArgsConstructor: Lombok generates a constructor for dependency injection.
- @Transactional: Ensures database operations in a booking transaction are committed or rolled back together.
- BookingMapper: Converts the saved entity into an API response.
*/
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ShowSeatReservationRepository showSeatReservationRepository;
    private final BookingMapper bookingMapper;

    private final ShowClient showClient;
    private final SeatClient seatClient;

    private final PricingService pricingService;
    private final SeatReservationService seatReservationService;
    private final BookingReferenceGenerator bookingReferenceGenerator;

    @Transactional
    public BookingResponse createBooking(
            String userId,
            String accessToken,
            CreateBookingRequest request) {

        /*
        Why validate the show first?
        - Confirms the show exists.
        - Prevents booking against an inactive show.
        - Retrieves the screenId, which we'll need to validate the selected seats.
        The Theatre Service currently returns only active shows through its lookup endpoint,
            so the status check is an additional defensive check.
        */

        // show logic
        ShowResponse show = showClient.getShow(
                request.showId(),
                accessToken
        );

        if (!"ACTIVE".equalsIgnoreCase(show.status())) {
            throw new IllegalArgumentException(
                    "Cannot book tickets for an inactive show"
            );
        }

        // Seat logic
        List<Long> seatIds = request.seatIds();

        // Reject duplicate seat IDs
        if (new HashSet<>(seatIds).size() != seatIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate seat IDs are not allowed"
            );
        }

        // Validate every seat against the show's screen
        List<SeatResponse> selectedSeats = seatIds.stream()
                .map(seatId -> seatClient.getSeat(
                        show.screenId(),
                        seatId,
                        accessToken
                ))
                .toList();

        // Ensure all selected seats are active
        boolean hasInactiveSeat = selectedSeats.stream()
                .anyMatch(seat -> !"ACTIVE".equalsIgnoreCase(seat.status()));

        if (hasInactiveSeat) {
            throw new IllegalArgumentException(
                    "One or more selected seats are inactive"
            );
        }

        // Pricing Logic
        Map<Long, BigDecimal> seatPrices = new HashMap<>();

        for (SeatResponse seat : selectedSeats) {

            BigDecimal price = pricingService.calculateSeatPrice(
                    request.showId(),
                    seat.seatType()
            );

            seatPrices.put(seat.id(), price);
        }

        /*
         If the user selects:
            - Seat 1 — REGULAR — ₹200
            - Seat 2 — PREMIUM — ₹300
            - Seat 3 — RECLINER — ₹500
            Then:
                Total = 200 + 300 + 500 = ₹1000
        */
        //We use BigDecimal rather than double to avoid floating-point precision problems in monetary calculations.
        BigDecimal totalAmount = seatPrices.values()
                .stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        // Create the Booking entity and its seat records
        /*
        Understand what we're setting
            Field	            Purpose
            bookingReference	Unique customer-facing booking ID
            userId             	Keycloak authenticated user
            showId	            Selected show
            totalAmount	        Calculated total
            status	            Initially PENDING
            expiresAt	        Reservation expiry after 10 minutes
        */
        Booking booking = new Booking();

        booking.setBookingReference(
                bookingReferenceGenerator.generate()
        );
        booking.setUserId(userId);
        booking.setShowId(request.showId());
        booking.setTotalAmount(totalAmount);
        booking.setStatus(Booking.Status.PENDING);

        // Hold seats for 10 minutes
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        Booking savedBooking = bookingRepository.save(booking);
        seatReservationService.reserveSeats(
                request.showId(),
                request.seatIds(),
                savedBooking.getId(),
                savedBooking.getExpiresAt()
        );

        for (SeatResponse seat : selectedSeats) {
            BookingSeat bookingSeat = new BookingSeat();

            bookingSeat.setBooking(savedBooking);
            bookingSeat.setSeatId(seat.id());
            bookingSeat.setPrice(seatPrices.get(seat.id()));

            savedBooking.getBookingSeats().add(bookingSeat);
        }

        return bookingMapper.toResponse(savedBooking);
    }

    /*
    Why use filter() for ownership?
    Suppose:
    - User A creates booking ID 1.
    - User B tries to retrieve booking ID 1.
    The API returns 404 Not Found instead of exposing User A's booking details.
     */
    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long bookingId, String userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .filter(b -> b.getUserId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"
                ));

        return bookingMapper.toResponse(booking);
    }

    @Transactional
    public BookingResponse confirmBooking(Long bookingId, String userId) {

        if (Boolean.getBoolean("bms.simulate-confirm-failure")) {
            throw new IllegalStateException(
                    "SIMULATED_BOOKING_CONFIRMATION_FAILURE"
            );
        }

        // 1. Lock the booking row
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Booking not found: " + bookingId));

        // This prevents one user from confirming another user's booking.
        if (!booking.getUserId().equals(userId)) {
            throw new EntityNotFoundException("Booking not found: " + bookingId);
        }

        // 2. Check booking status
        if (booking.getStatus() != Booking.Status.PENDING) {
            throw new IllegalArgumentException(
                    "Cannot confirm booking with status: "
                            + booking.getStatus());
        }

        // 3. Check booking expiry
        if (booking.getExpiresAt() == null ||
                !booking.getExpiresAt().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Booking has expired. Cannot confirm payment.");
        }

        // 4. Fetch HELD seat reservations
        List<ShowSeatReservation> reservations =
                showSeatReservationRepository
                        .findByBookingIdAndStatus(
                                bookingId,
                                ShowSeatReservation.ReservationStatus.HELD);

        if (reservations.size() != booking.getBookingSeats().size()) {
            throw new IllegalArgumentException(
                    "Some seat reservations are no longer available.");
        }

        // 5. Mark all reservations as BOOKED
        reservations.forEach(reservation ->
                reservation.setStatus(ShowSeatReservation.ReservationStatus.BOOKED));

        // 6. Confirm booking
        booking.setStatus(Booking.Status.CONFIRMED);

        // 7. Save changes
        Booking savedBooking = bookingRepository.save(booking);

        return bookingMapper.toResponse(savedBooking);
    }


    @Transactional
    public BookingResponse cancelBooking(Long bookingId, String userId) {

        // 1. Lock the booking row
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Booking not found: " + bookingId));

        // 2. Verify ownership
        if (!booking.getUserId().equals(userId)) {
            throw new EntityNotFoundException("Booking not found: " + bookingId);
        }

        // 3. Allow cancellation only for PENDING or CONFIRMED bookings
        if (booking.getStatus() != Booking.Status.PENDING
                && booking.getStatus() != Booking.Status.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Cannot cancel booking with status: " + booking.getStatus());
        }

        // 4. Release held/booked seats
        seatReservationService.releaseSeats(bookingId);

        // 5. Update booking status
        booking.setStatus(Booking.Status.CANCELLED);

        Booking savedBooking = bookingRepository.save(booking);

        return bookingMapper.toResponse(savedBooking);
    }
}