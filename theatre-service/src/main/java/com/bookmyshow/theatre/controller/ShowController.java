
package com.bookmyshow.theatre.controller;

import com.bookmyshow.theatre.dto.CreateShowRequest;
import com.bookmyshow.theatre.dto.ShowResponse;
import com.bookmyshow.theatre.dto.UpdateShowRequest;
import com.bookmyshow.theatre.service.ShowService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/screens/{screenId}/shows")
@RequiredArgsConstructor
public class ShowController {

    private final ShowService showService;

    // Create show - ADMIN only
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ShowResponse createShow(
            @PathVariable Long screenId,
            @Valid @RequestBody CreateShowRequest request) {

        return showService.createShow(screenId, request);
    }

    // Get shows by screen and date - USER / ADMIN
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<ShowResponse> getShows(
            @PathVariable Long screenId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate showDate) {

        return showService.getShowsByScreenAndDate(
                screenId, showDate);
    }

    // Get show by ID - USER / ADMIN
    @GetMapping("/{showId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ShowResponse getShowById(
            @PathVariable Long screenId,
            @PathVariable Long showId) {

        return showService.getShowById(screenId, showId);
    }

    // Update show - ADMIN only
    @PutMapping("/{showId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ShowResponse updateShow(
            @PathVariable Long screenId,
            @PathVariable Long showId,
            @Valid @RequestBody UpdateShowRequest request) {

        return showService.updateShow(screenId, showId, request);
    }

    // Deactivate show - ADMIN only
    @DeleteMapping("/{showId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deactivateShow(
            @PathVariable Long screenId,
            @PathVariable Long showId) {

        showService.deactivateShow(screenId, showId);
    }

    /*
    Why this approach?
    - Booking Service knows only showId.
    - Theatre Service returns screenId.
    - Booking Service can then validate selected seats against that screen.
    - No cross-service database access is needed.
        Also, your existing getShowById(Long showId) already filters out inactive shows.
     */
    @GetMapping("/details/{showId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ShowResponse getShowDetails(
            @PathVariable Long showId) {

        return showService.getShowById(showId);
    }
}