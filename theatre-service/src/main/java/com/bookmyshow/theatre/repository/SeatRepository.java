package com.bookmyshow.theatre.repository;

import com.bookmyshow.theatre.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByScreenId(Long screenId);

    List<Seat> findByScreenIdAndStatus(
            Long screenId,
            Seat.Status status
    );

    Optional<Seat> findByIdAndScreenId(Long id, Long screenId);

    boolean existsByScreenIdAndSeatRowAndSeatNumber(
            Long screenId,
            String seatRow,
            Integer seatNumber
    );
}