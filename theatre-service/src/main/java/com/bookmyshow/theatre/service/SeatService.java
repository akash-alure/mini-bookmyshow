
package com.bookmyshow.theatre.service;

import com.bookmyshow.theatre.dto.BulkSeatRequest;
import com.bookmyshow.theatre.dto.CreateSeatRequest;
import com.bookmyshow.theatre.dto.SeatResponse;
import com.bookmyshow.theatre.entity.Screen;
import com.bookmyshow.theatre.entity.Seat;
import com.bookmyshow.theatre.repository.ScreenRepository;
import com.bookmyshow.theatre.repository.SeatRepository;
import com.bookmyshow.theatre.dto.UpdateSeatRequest;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final ScreenRepository screenRepository;

    /*
    When creating a seat:
        1. Verify that the screen exists and is ACTIVE.
        2. Check whether the same row and seat number already exist.
        3. Create the seat and associate it with the screen.
        4. Save it in MySQL.
        5. Return the response DTO.
     */
    @Transactional
    public SeatResponse createSeat(Long screenId, CreateSeatRequest request) {

        Screen screen = screenRepository.findById(screenId)
                .filter(s -> s.getStatus() == Screen.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException("Active screen not found"));

        boolean seatExists = seatRepository
                .existsByScreenIdAndSeatRowAndSeatNumber(
                        screenId,
                        request.getSeatRow(),
                        request.getSeatNumber()
                );

        if (seatExists) {
            throw new IllegalArgumentException(
                    "Seat already exists in this screen");
        }

        Seat seat = new Seat();
        seat.setSeatRow(request.getSeatRow().trim().toUpperCase());
        seat.setSeatNumber(request.getSeatNumber());
        seat.setSeatType(request.getSeatType());
        seat.setScreen(screen);

        Seat savedSeat = seatRepository.save(seat);

        return mapToResponse(savedSeat);
    }

    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByScreen(Long screenId) {

        Screen screen = screenRepository.findById(screenId)
                .filter(s -> s.getStatus() == Screen.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException("Active screen not found"));

        return seatRepository
                .findByScreenIdAndStatus(screenId, Seat.Status.ACTIVE)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SeatResponse getSeatById(Long screenId, Long seatId) {

        Seat seat = seatRepository
                .findByIdAndScreenId(seatId, screenId)
                .filter(s -> s.getStatus() == Seat.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException("Active seat not found"));

        return mapToResponse(seat);
    }

    @Transactional
    public SeatResponse updateSeat(
            Long screenId,
            Long seatId,
            UpdateSeatRequest request) {

        Seat seat = seatRepository
                .findByIdAndScreenId(seatId, screenId)
                .filter(s -> s.getStatus() == Seat.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException("Active seat not found"));

        String newRow = request.getSeatRow().trim().toUpperCase();

        boolean duplicateSeat = seatRepository
                .existsByScreenIdAndSeatRowAndSeatNumber(
                        screenId,
                        newRow,
                        request.getSeatNumber()
                );

        boolean sameSeat = seat.getSeatRow().equalsIgnoreCase(newRow)
                && seat.getSeatNumber().equals(request.getSeatNumber());

        if (duplicateSeat && !sameSeat) {
            throw new IllegalArgumentException(
                    "Another seat with this row and number already exists");
        }

        seat.setSeatRow(newRow);
        seat.setSeatNumber(request.getSeatNumber());
        seat.setSeatType(request.getSeatType());

        Seat updatedSeat = seatRepository.save(seat);

        return mapToResponse(updatedSeat);
    }

    @Transactional
    public void deactivateSeat(Long screenId, Long seatId) {

        Seat seat = seatRepository
                .findByIdAndScreenId(seatId, screenId)
                .filter(s -> s.getStatus() == Seat.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException("Active seat not found"));

        seat.setStatus(Seat.Status.INACTIVE);

        seatRepository.save(seat);
    }

    /*
    Important design notes:
    - @Transactional ensures the entire layout is saved atomically.
    - The unique database constraint remains the final protection against duplicate seats.
    - This version supports up to 26 rows (A–Z), because it uses single-letter row names.
    - We can later add limits on total seats to prevent excessively large requests.
    */
    @Transactional
    public List<SeatResponse> createSeatsInBulk(
            Long screenId,
            BulkSeatRequest request) {

        Screen screen = screenRepository.findById(screenId)
                .filter(s -> s.getStatus() == Screen.Status.ACTIVE)
                .orElseThrow(() ->
                        new EntityNotFoundException("Active screen not found"));

        if (!seatRepository.findByScreenId(screenId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Seats already exist for this screen");
        }

        int numberOfRows = request.getNumberOfRows();
        int seatsPerRow = request.getSeatsPerRow();

        Seat.SeatType[] rowTypes = new Seat.SeatType[numberOfRows];

        for (BulkSeatRequest.RowSeatType range : request.getRowSeatTypes()) {

            int from = range.getFromRow();
            int to = range.getToRow();

            if (from < 1 || to > numberOfRows || from > to) {
                throw new IllegalArgumentException("Invalid row range");
            }

            for (int i = from - 1; i < to; i++) {
                if (rowTypes[i] != null) {
                    throw new IllegalArgumentException(
                            "Overlapping row ranges detected");
                }

                rowTypes[i] = range.getSeatType();
            }
        }

        for (Seat.SeatType type : rowTypes) {
            if (type == null) {
                throw new IllegalArgumentException(
                        "Every row must have a seat type");
            }
        }

        List<Seat> seats = new ArrayList<>();

        for (int row = 0; row < numberOfRows; row++) {

            String rowName = String.valueOf((char) ('A' + row));

            for (int seatNumber = 1; seatNumber <= seatsPerRow; seatNumber++) {

                Seat seat = new Seat();
                seat.setSeatRow(rowName);
                seat.setSeatNumber(seatNumber);
                seat.setSeatType(rowTypes[row]);
                seat.setScreen(screen);

                seats.add(seat);
            }
        }

        List<Seat> savedSeats = seatRepository.saveAll(seats);

        return savedSeats.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private SeatResponse mapToResponse(Seat seat) {
        return new SeatResponse(
                seat.getId(),
                seat.getSeatRow(),
                seat.getSeatNumber(),
                seat.getSeatType(),
                seat.getStatus(),
                seat.getScreen().getId(),
                seat.getCreatedAt()
        );
    }
}