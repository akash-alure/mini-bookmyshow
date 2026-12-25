
package com.bookmyshow.theatre.client;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.bookmyshow.theatre.exception.MovieServiceUnavailableException;

@Component
public class MovieClient {

    private final RestClient restClient;

    /*
    We are not calling localhost:8082.
        Instead:
        1. RestClient sends a request for MOVIE-SERVICE.
        2. Spring Cloud LoadBalancer resolves the service name through Eureka.
        3. It selects a registered Movie Service instance.
        4. The request reaches /api/movies/{id}.
    */
    public MovieClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://MOVIE-SERVICE")
                .build();
    }

    public boolean movieExists(Long movieId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            throw new IllegalStateException(
                    "Authenticated JWT is missing"
            );
        }

        String token = jwtAuth.getToken().getTokenValue();

        try {
            restClient.get()
                    .uri("/api/movies/{movieId}", movieId)
                    .headers(headers -> headers.setBearerAuth(token))
                    .retrieve()
                    .toBodilessEntity();

            return true;

        } catch (RestClientResponseException ex) {

            if (ex.getStatusCode().value() == 404) {
                return false;
            }

            if (ex.getStatusCode().is4xxClientError()) {
                throw ex;
            }

            throw new MovieServiceUnavailableException(
                    "Movie Service returned an error",
                    ex
            );

        } catch (ResourceAccessException ex) {

            throw new MovieServiceUnavailableException(
                    "Movie Service is unavailable or timed out",
                    ex
            );
        }
    }
}