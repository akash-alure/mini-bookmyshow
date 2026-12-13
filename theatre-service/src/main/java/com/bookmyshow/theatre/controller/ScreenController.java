
package com.bookmyshow.theatre.controller;

import com.bookmyshow.theatre.dto.CreateScreenRequest;
import com.bookmyshow.theatre.dto.ScreenResponse;
import com.bookmyshow.theatre.dto.UpdateScreenRequest;
import com.bookmyshow.theatre.service.ScreenService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres/{theatreId}/screens")
@RequiredArgsConstructor
public class ScreenController {

    private final ScreenService screenService;

    // Create screen - ADMIN only
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ScreenResponse createScreen(
            @PathVariable Long theatreId,
            @Valid @RequestBody CreateScreenRequest request) {

        return screenService.createScreen(theatreId, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<ScreenResponse> getScreensByTheatre(
            @PathVariable Long theatreId) {

        return screenService.getScreensByTheatre(theatreId);
    }

    @GetMapping("/{screenId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ScreenResponse getScreenById(
            @PathVariable Long theatreId,
            @PathVariable Long screenId) {

        return screenService.getScreenById(theatreId, screenId);
    }

    @PutMapping("/{screenId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ScreenResponse updateScreen(
            @PathVariable Long theatreId,
            @PathVariable Long screenId,
            @Valid @RequestBody UpdateScreenRequest request) {

        return screenService.updateScreen(theatreId, screenId, request);
    }

    @DeleteMapping("/{screenId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateScreen(
            @PathVariable Long theatreId,
            @PathVariable Long screenId) {

        screenService.deactivateScreen(theatreId, screenId);
    }
}