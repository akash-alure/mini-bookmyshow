package com.bookmyshow.booking.client;

import com.bookmyshow.booking.client.dto.SeatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
@RequiredArgsConstructor
public class SeatClient {

    private final RestClient.Builder restClientBuilder;

    public SeatResponse getSeat(
            Long screenId,
            Long seatId,
            String accessToken) {
        try {
            return restClientBuilder.build()
                    .get()
                    .uri(
                            "http://THEATRE-SERVICE/api/screens/{screenId}/seats/{seatId}",
                            screenId,
                            seatId
                    )
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(SeatResponse.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new IllegalArgumentException("Seat not found: " + seatId);
            }
            throw ex;
        }
    }
}