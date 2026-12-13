
package com.bookmyshow.theatre.service;

import com.bookmyshow.theatre.dto.CreateTheatreRequest;
import com.bookmyshow.theatre.dto.TheatreResponse;
import com.bookmyshow.theatre.entity.Theatre;
import com.bookmyshow.theatre.repository.TheatreRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TheatreService {

    private final TheatreRepository theatreRepository;

    public TheatreService(TheatreRepository theatreRepository) {
        this.theatreRepository = theatreRepository;
    }

    public TheatreResponse createTheatre(CreateTheatreRequest request) {

        Theatre theatre = new Theatre();

        theatre.setName(request.getName());
        theatre.setCity(request.getCity());
        theatre.setAddress(request.getAddress());

        Theatre savedTheatre = theatreRepository.save(theatre);

        return mapToResponse(savedTheatre);
    }

    @Transactional(readOnly = true)
    public List<TheatreResponse> getAllTheatres() {
        return theatreRepository.findByStatus("ACTIVE")
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TheatreResponse getTheatreById(Long id) {
        Theatre theatre = theatreRepository.findById(id)
                .filter(t -> "ACTIVE".equals(t.getStatus()))
                .orElseThrow(() ->
                        new RuntimeException("Active theatre not found"));

        return mapToResponse(theatre);
    }

    @Transactional(readOnly = true)
    public List<TheatreResponse> getTheatresByCity(String city) {
        return theatreRepository
                .findByCityIgnoreCaseAndStatus(city, "ACTIVE")
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public TheatreResponse updateTheatre(
            Long id,
            CreateTheatreRequest request) {

        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Theatre not found with id: " + id));

        theatre.setName(request.getName());
        theatre.setCity(request.getCity());
        theatre.setAddress(request.getAddress());

        return mapToResponse(theatreRepository.save(theatre));
    }

    public void deleteTheatre(Long id) {

        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Theatre not found with id: " + id));

        // Soft delete
        theatre.setStatus("INACTIVE");

        theatreRepository.save(theatre);
    }

    private TheatreResponse mapToResponse(Theatre theatre) {

        return new TheatreResponse(
                theatre.getId(),
                theatre.getName(),
                theatre.getCity(),
                theatre.getAddress(),
                theatre.getStatus(),
                theatre.getCreatedAt()
        );
    }
}