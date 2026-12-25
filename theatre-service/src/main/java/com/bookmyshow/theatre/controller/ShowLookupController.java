package com.bookmyshow.theatre.controller;

import com.bookmyshow.theatre.dto.ShowResponse;
import com.bookmyshow.theatre.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
public class ShowLookupController {

    private final ShowService showService;

    @GetMapping("/{showId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ShowResponse getShowById(
            @PathVariable Long showId) {

        return showService.getShowById(showId);
    }
}