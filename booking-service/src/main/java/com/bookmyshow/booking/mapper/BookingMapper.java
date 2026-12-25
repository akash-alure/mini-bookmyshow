package com.bookmyshow.booking.mapper;

import com.bookmyshow.booking.dto.BookingResponse;
import com.bookmyshow.booking.entity.Booking;
import com.bookmyshow.booking.entity.BookingSeat;
import org.springframework.stereotype.Component;

import java.util.List;
/*
Why use a mapper?
- Keeps mapping logic out of the service.
- Converts Booking and its associated seats into API response DTOs.
- Makes future response changes easier to maintain.
*/
@Component
public class BookingMapper {

    public BookingResponse toResponse(Booking booking) {

        List<BookingResponse.BookingSeatResponse> seats =
                booking.getBookingSeats()
                        .stream()
                        .map(this::toSeatResponse)
                        .toList();

        return new BookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                booking.getUserId(),
                booking.getShowId(),
                seats,
                booking.getTotalAmount(),
                booking.getStatus().name(),
                booking.getCreatedAt(),
                booking.getExpiresAt()
        );
    }

    private BookingResponse.BookingSeatResponse toSeatResponse(
            BookingSeat bookingSeat) {

        return new BookingResponse.BookingSeatResponse(
                bookingSeat.getSeatId(),
                bookingSeat.getPrice()
        );
    }
}