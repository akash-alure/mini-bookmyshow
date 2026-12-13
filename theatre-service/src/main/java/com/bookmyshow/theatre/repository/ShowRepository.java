
package com.bookmyshow.theatre.repository;

import com.bookmyshow.theatre.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ShowRepository extends JpaRepository<Show, Long> {

    List<Show> findByScreenIdAndShowDateAndStatus(
            Long screenId,
            LocalDate showDate,
            Show.Status status
    );

    List<Show> findByMovieIdAndStatus(
            Long movieId,
            Show.Status status
    );

    List<Show> findByShowDateAndStatus(
            LocalDate showDate,
            Show.Status status
    );

    boolean existsByScreenIdAndShowDateAndStartTimeAndStatus(
            Long screenId,
            LocalDate showDate,
            LocalTime startTime,
            Show.Status status
    );

    Optional<Show> findByIdAndScreenId(Long id, Long screenId);
}