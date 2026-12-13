package com.bookmyshow.theatre.repository;

import com.bookmyshow.theatre.entity.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TheatreRepository extends JpaRepository<Theatre, Long> {

    List<Theatre> findByStatus(String status);

    List<Theatre> findByCityIgnoreCaseAndStatus(
            String city, String status);
}