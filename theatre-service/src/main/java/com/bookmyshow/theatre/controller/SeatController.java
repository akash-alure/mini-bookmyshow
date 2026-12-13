
package com.bookmyshow.theatre.controller;

import com.bookmyshow.theatre.dto.BulkSeatRequest;
import com.bookmyshow.theatre.dto.CreateSeatRequest;
import com.bookmyshow.theatre.dto.SeatResponse;
import com.bookmyshow.theatre.dto.UpdateSeatRequest;
import com.bookmyshow.theatre.service.SeatService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/screens/{screenId}/seats")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public SeatResponse createSeat(
            @PathVariable Long screenId,
            @Valid @RequestBody CreateSeatRequest request) {

        return seatService.createSeat(screenId, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<SeatResponse> getSeatsByScreen(
            @PathVariable Long screenId) {

        return seatService.getSeatsByScreen(screenId);
    }

    @GetMapping("/{seatId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public SeatResponse getSeatById(
            @PathVariable Long screenId,
            @PathVariable Long seatId) {

        return seatService.getSeatById(screenId, seatId);
    }

    @PutMapping("/{seatId}")
    @PreAuthorize("hasRole('ADMIN')")
    public SeatResponse updateSeat(
            @PathVariable Long screenId,
            @PathVariable Long seatId,
            @Valid @RequestBody UpdateSeatRequest request) {

        return seatService.updateSeat(screenId, seatId, request);
    }

    @DeleteMapping("/{seatId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateSeat(
            @PathVariable Long screenId,
            @PathVariable Long seatId) {

        seatService.deactivateSeat(screenId, seatId);
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public List<SeatResponse> createSeatsInBulk(
            @PathVariable Long screenId,
            @Valid @RequestBody BulkSeatRequest request) {

        return seatService.createSeatsInBulk(screenId, request);
    }
}