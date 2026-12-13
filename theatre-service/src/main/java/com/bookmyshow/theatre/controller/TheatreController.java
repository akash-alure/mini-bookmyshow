
package com.bookmyshow.theatre.controller;

import com.bookmyshow.theatre.dto.CreateTheatreRequest;
import com.bookmyshow.theatre.dto.TheatreResponse;
import com.bookmyshow.theatre.service.TheatreService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres")
public class TheatreController {

    private final TheatreService theatreService;

    public TheatreController(TheatreService theatreService) {
        this.theatreService = theatreService;
    }

    // ADMIN can create theatre
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TheatreResponse createTheatre(
            @Valid @RequestBody CreateTheatreRequest request) {

        return theatreService.createTheatre(request);
    }

    // USER and ADMIN can view theatres
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<TheatreResponse> getAllTheatres() {

        return theatreService.getAllTheatres();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public TheatreResponse getTheatreById(@PathVariable Long id) {

        return theatreService.getTheatreById(id);
    }

    @GetMapping("/city/{city}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<TheatreResponse> getTheatresByCity(
            @PathVariable String city) {

        return theatreService.getTheatresByCity(city);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TheatreResponse updateTheatre(
            @PathVariable Long id,
            @Valid @RequestBody CreateTheatreRequest request) {

        return theatreService.updateTheatre(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTheatre(@PathVariable Long id) {

        theatreService.deleteTheatre(id);
    }
}