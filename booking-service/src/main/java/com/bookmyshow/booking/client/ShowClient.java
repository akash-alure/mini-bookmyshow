package com.bookmyshow.booking.client;

import com.bookmyshow.booking.client.dto.ShowResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
@RequiredArgsConstructor
public class ShowClient {

    private final RestClient.Builder restClientBuilder;

    public ShowResponse getShow(Long showId, String accessToken) {
        try {
            return restClientBuilder.build()
                    .get()
                    .uri("http://THEATRE-SERVICE/api/shows/{showId}", showId)
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(ShowResponse.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new IllegalArgumentException(
                        "Show not found or inactive: " + showId);
            }
            throw ex;
        }
    }
}