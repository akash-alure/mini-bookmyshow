package com.bookmyshow.movie.service;

import com.bookmyshow.movie.dto.CreateMovieRequest;
import com.bookmyshow.movie.dto.MovieResponse;
import com.bookmyshow.movie.entity.Movie;
import com.bookmyshow.movie.repository.MovieRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Transactional
    public MovieResponse createMovie(CreateMovieRequest request) {

        Movie movie = new Movie();

        movie.setTitle(request.title());
        movie.setGenre(request.genre());
        movie.setLanguage(request.language());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setReleaseDate(request.releaseDate());
        movie.setDescription(request.description());

        return mapToResponse(movieRepository.save(movie));
    }

    @Transactional(readOnly = true)
    public MovieResponse getMovie(Long id) {

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Movie not found"
                ));

        return mapToResponse(movie);
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getAllMovies() {

        return movieRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> searchByGenre(String genre) {

        return movieRepository.findByGenreIgnoreCase(genre)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private MovieResponse mapToResponse(Movie movie) {

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getGenre(),
                movie.getLanguage(),
                movie.getDurationMinutes(),
                movie.getReleaseDate(),
                movie.getDescription()
        );
    }
}