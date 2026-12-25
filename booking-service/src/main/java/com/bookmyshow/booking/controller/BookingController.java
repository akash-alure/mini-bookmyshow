package com.bookmyshow.booking.controller;

import com.bookmyshow.booking.dto.BookingResponse;
import com.bookmyshow.booking.dto.CreateBookingRequest;
import com.bookmyshow.booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    /*
    Understand these important points:
        1. @AuthenticationPrincipal Jwt jwt gives us the authenticated user's JWT.
        2. jwt.getSubject() extracts the Keycloak user ID (sub claim).
        3. We do not accept userId from the request body.
            This prevents a user from creating bookings on behalf of another user.
        4. @Valid triggers validation on CreateBookingRequest.
        5. 201 CREATED is returned when booking creation succeeds.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateBookingRequest request) {

        String userId = jwt.getSubject();

        return bookingService.createBooking(
                jwt.getSubject(),
                jwt.getTokenValue(),
                request
        );
    }

    @GetMapping("/{bookingId}")
    public BookingResponse getBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal Jwt jwt) {

        return bookingService.getBooking(
                bookingId,
                jwt.getSubject()
        );
    }

    @PostMapping("/{bookingId}/confirm")
    public BookingResponse confirmBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal Jwt jwt) {

        return bookingService.confirmBooking(
                bookingId,
                jwt.getSubject()
        );
    }

    /*
    - Accepts the booking ID from the URL.
    - Extracts the authenticated user's ID from the Keycloak JWT.
    - Calls BookingService.cancelBooking().
    - Verifies ownership, releases held seats, and marks the booking CANCELLED.
     */
    @PostMapping("/{bookingId}/cancel")
    public BookingResponse cancelBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal Jwt jwt) {

        return bookingService.cancelBooking(
                bookingId,
                jwt.getSubject()
        );
    }
}