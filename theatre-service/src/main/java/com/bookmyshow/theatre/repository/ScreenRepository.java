
package com.bookmyshow.theatre.repository;

import com.bookmyshow.theatre.entity.Screen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScreenRepository extends JpaRepository<Screen, Long> {

    // Find all screens belonging to a theatre
    List<Screen> findByTheatreId(Long theatreId);

    // Find active screens belonging to a theatre
    List<Screen> findByTheatreIdAndStatus(
            Long theatreId,
            Screen.Status status
    );

    // Find a screen by ID within a particular theatre
    Optional<Screen> findByIdAndTheatreId(
            Long id,
            Long theatreId
    );

    // Prevent duplicate screen names within a theatre
    boolean existsByTheatreIdAndNameIgnoreCase(
            Long theatreId,
            String name
    );
}