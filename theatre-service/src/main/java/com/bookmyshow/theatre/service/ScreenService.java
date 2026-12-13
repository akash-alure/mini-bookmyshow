
package com.bookmyshow.theatre.service;

import com.bookmyshow.theatre.dto.CreateScreenRequest;
import com.bookmyshow.theatre.dto.ScreenResponse;
import com.bookmyshow.theatre.entity.Screen;
import com.bookmyshow.theatre.entity.Theatre;
import com.bookmyshow.theatre.repository.ScreenRepository;
import com.bookmyshow.theatre.repository.TheatreRepository;
import com.bookmyshow.theatre.dto.UpdateScreenRequest;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final TheatreRepository theatreRepository;

    @Transactional
    public ScreenResponse createScreen(
            Long theatreId,
            CreateScreenRequest request) {

        // 1. Find the theatre
        Theatre theatre = theatreRepository.findById(theatreId)
                .filter(t -> "ACTIVE".equals(t.getStatus()))
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Active theatre not found: " + theatreId));

        // 2. Check duplicate screen name within this theatre
        if (screenRepository.existsByTheatreIdAndNameIgnoreCase(
                theatreId, request.getName())) {
            throw new IllegalArgumentException(
                    "Screen name already exists in this theatre");
        }

        // 3. Create Screen entity
        Screen screen = new Screen();
        screen.setName(request.getName());
        screen.setScreenType(request.getScreenType());
        screen.setTotalSeats(request.getTotalSeats());
        screen.setTheatre(theatre);

        // 4. Save screen
        Screen savedScreen = screenRepository.save(screen);

        // 5. Convert entity to response DTO
        return mapToResponse(savedScreen);
    }

    @Transactional(readOnly = true)
    public List<ScreenResponse> getScreensByTheatre(Long theatreId) {

        Theatre theatre = theatreRepository.findById(theatreId)
                .filter(t -> "ACTIVE".equals(t.getStatus()))
                .orElseThrow(() ->
                        new EntityNotFoundException("Active theatre not found"));

        return screenRepository.findByTheatreIdAndStatus(
                        theatreId, Screen.Status.ACTIVE)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ScreenResponse getScreenById(Long theatreId, Long screenId) {

        Screen screen = screenRepository
                .findByIdAndTheatreId(screenId, theatreId)
                .filter(s -> s.getStatus() == Screen.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException("Active screen not found"));

        return mapToResponse(screen);
    }

    @Transactional
    public ScreenResponse updateScreen(
            Long theatreId,
            Long screenId,
            UpdateScreenRequest request) {

        Screen screen = screenRepository
                .findByIdAndTheatreId(screenId, theatreId)
                .filter(s -> s.getStatus() == Screen.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException("Active screen not found"));

        boolean duplicateName = screenRepository
                .existsByTheatreIdAndNameIgnoreCase(theatreId, request.getName());

        if (duplicateName && !screen.getName().equalsIgnoreCase(request.getName())) {
            throw new IllegalArgumentException(
                    "Another screen with this name already exists in this theatre");
        }

        screen.setName(request.getName());
        screen.setScreenType(request.getScreenType());
        screen.setTotalSeats(request.getTotalSeats());

        Screen updatedScreen = screenRepository.save(screen);

        return mapToResponse(updatedScreen);
    }

    @Transactional
    public void deactivateScreen(Long theatreId, Long screenId) {

        Screen screen = screenRepository
                .findByIdAndTheatreId(screenId, theatreId)
                .filter(s -> s.getStatus() == Screen.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException("Active screen not found"));

        screen.setStatus(Screen.Status.INACTIVE);

        screenRepository.save(screen);
    }

    private ScreenResponse mapToResponse(Screen screen) {
        return new ScreenResponse(
                screen.getId(),
                screen.getName(),
                screen.getScreenType(),
                screen.getTotalSeats(),
                screen.getStatus(),
                screen.getTheatre().getId(),
                screen.getCreatedAt()
        );
    }
}