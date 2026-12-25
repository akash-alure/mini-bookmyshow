package com.bookmyshow.payment.client;

import com.bookmyshow.payment.client.dto.BookingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
@RequiredArgsConstructor
public class BookingClient {

    private final RestClient.Builder restClientBuilder;

    public BookingResponse getBooking(Long bookingId, String accessToken) {

        try {
            return restClientBuilder.build()
                    .get()
                    .uri("http://BOOKING-SERVICE/api/bookings/{bookingId}", bookingId)
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + accessToken
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(BookingResponse.class);

        } catch (RestClientResponseException ex) {

            if (ex.getStatusCode().value() == 404) {
                throw new IllegalArgumentException(
                        "Booking not found: " + bookingId
                );
            }

            throw ex;
        }
    }

    public BookingResponse confirmBooking(Long bookingId, String accessToken) {
        return restClientBuilder.build()
                .post()
                .uri("http://BOOKING-SERVICE/api/bookings/{bookingId}/confirm", bookingId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(BookingResponse.class);
    }

    public BookingResponse cancelBooking(Long bookingId, String accessToken) {
        return restClientBuilder.build()
                .post()
                .uri("http://BOOKING-SERVICE/api/bookings/{bookingId}/cancel", bookingId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(BookingResponse.class);
    }
}