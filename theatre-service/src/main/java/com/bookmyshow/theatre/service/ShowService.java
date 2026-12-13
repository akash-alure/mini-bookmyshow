
package com.bookmyshow.theatre.service;

import com.bookmyshow.theatre.client.MovieClient;
import com.bookmyshow.theatre.dto.CreateShowRequest;
import com.bookmyshow.theatre.dto.ShowResponse;
import com.bookmyshow.theatre.dto.UpdateShowRequest;
import com.bookmyshow.theatre.entity.Screen;
import com.bookmyshow.theatre.entity.Show;
import com.bookmyshow.theatre.repository.ScreenRepository;
import com.bookmyshow.theatre.repository.ShowRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ShowService {

    private final ShowRepository showRepository;
    private final ScreenRepository screenRepository;

    private final MovieClient movieClient;

    public ShowResponse createShow(
            Long screenId,
            CreateShowRequest request) {

        Screen screen = getActiveScreen(screenId);

        validateShowTiming(request.startTime(), request.endTime());

        validateNoOverlap(
                screenId,
                request.showDate(),
                request.startTime(),
                request.endTime(),
                null
        );

        Show show = new Show();
        show.setMovieId(request.movieId());
        show.setScreen(screen);
        show.setShowDate(request.showDate());
        show.setStartTime(request.startTime());
        show.setEndTime(request.endTime());
        show.setLanguage(request.language());
        show.setFormat(request.format());
        show.setStatus(Show.Status.ACTIVE);

        if (!movieClient.movieExists(request.movieId())) {
            throw new IllegalArgumentException(
                    "Movie not found with ID: " + request.movieId()
            );
        }

        return mapToResponse(showRepository.save(show));
    }

    @Transactional(readOnly = true)
    public List<ShowResponse> getShowsByScreenAndDate(
            Long screenId,
            LocalDate showDate) {

        getActiveScreen(screenId);

        return showRepository
                .findByScreenIdAndShowDateAndStatus(
                        screenId,
                        showDate,
                        Show.Status.ACTIVE
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShowResponse getShowById(Long showId) {

        Show show = getActiveShow(showId);

        return mapToResponse(show);
    }

    public ShowResponse updateShow(
            Long screenId,
            Long showId,
            UpdateShowRequest request) {

        Show show = getActiveShow(screenId, showId);

        validateShowTiming(request.startTime(), request.endTime());

        validateNoOverlap(
                show.getScreen().getId(),
                request.showDate(),
                request.startTime(),
                request.endTime(),
                showId
        );

        show.setMovieId(request.movieId());
        show.setShowDate(request.showDate());
        show.setStartTime(request.startTime());
        show.setEndTime(request.endTime());
        show.setLanguage(request.language());
        show.setFormat(request.format());

        return mapToResponse(showRepository.save(show));
    }

    public void deactivateShow(Long screenId, Long showId) {
        Show show = getActiveShow(screenId, showId);
        show.setStatus(Show.Status.INACTIVE);
        showRepository.save(show);
    }

    private Screen getActiveScreen(Long screenId) {

        return screenRepository.findById(screenId)
                .filter(screen ->
                        screen.getStatus() == Screen.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Active screen not found: " + screenId
                        ));
    }

    private Show getActiveShow(Long showId) {

        return showRepository.findById(showId)
                .filter(show ->
                        show.getStatus() == Show.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Active show not found: " + showId
                        ));
    }

    private void validateShowTiming(
            LocalTime startTime,
            LocalTime endTime) {

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be after start time"
            );
        }
    }

    /*
    For example:
        Existing show	New show	Result
        10 AM–1 PM	    12 PM–3 PM	Rejected
        10 AM–1 PM	    1 PM–4 PM	Allowed
        10 AM–1 PM	    2 PM–4 PM	Allowed
     */
    private void validateNoOverlap(
            Long screenId,
            LocalDate showDate,
            LocalTime newStart,
            LocalTime newEnd,
            Long excludeShowId) {

        List<Show> existingShows =
                showRepository.findByScreenIdAndShowDateAndStatus(
                        screenId,
                        showDate,
                        Show.Status.ACTIVE
                );

        boolean overlapping = existingShows.stream()
                .filter(existing ->
                        excludeShowId == null ||
                                !existing.getId().equals(excludeShowId))
                .anyMatch(existing ->
                        newStart.isBefore(existing.getEndTime())
                                && newEnd.isAfter(existing.getStartTime())
                );

        if (overlapping) {
            throw new IllegalArgumentException(
                    "Show timing overlaps with an existing show"
            );
        }
    }

    private Show getActiveShow(Long screenId, Long showId) {

        return showRepository.findByIdAndScreenId(showId, screenId)
                .filter(show -> show.getStatus() == Show.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Active show not found for this screen"
                        ));
    }

    public ShowResponse getShowById(Long screenId, Long showId) {
        return mapToResponse(getActiveShow(screenId, showId));
    }

    private ShowResponse mapToResponse(Show show) {

        return new ShowResponse(
                show.getId(),
                show.getMovieId(),
                show.getScreen().getId(),
                show.getShowDate(),
                show.getStartTime(),
                show.getEndTime(),
                show.getLanguage(),
                show.getFormat(),
                show.getStatus(),
                show.getCreatedAt(),
                show.getUpdatedAt()
        );
    }
}