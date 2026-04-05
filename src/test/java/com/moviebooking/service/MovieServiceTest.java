package com.moviebooking.service;

import com.moviebooking.dto.request.MovieRequest;
import com.moviebooking.dto.response.MovieResponse;
import com.moviebooking.entity.Movie;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie sampleMovie;
    private MovieRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleMovie = Movie.builder()
                .id(1L).title("Inception").genre("Sci-Fi")
                .durationMinutes(148).language("English")
                .rating("PG-13").status(Movie.MovieStatus.NOW_SHOWING).build();

        sampleRequest = new MovieRequest();
        sampleRequest.setTitle("Inception");
        sampleRequest.setGenre("Sci-Fi");
        sampleRequest.setDurationMinutes(148);
        sampleRequest.setLanguage("English");
        sampleRequest.setRating("PG-13");
        sampleRequest.setStatus(Movie.MovieStatus.NOW_SHOWING);
    }

    @Test
    void addMovie_shouldReturnMovieResponse() {
        when(movieRepository.save(any(Movie.class))).thenReturn(sampleMovie);
        MovieResponse response = movieService.addMovie(sampleRequest);
        assertThat(response.getTitle()).isEqualTo("Inception");
        verify(movieRepository, times(1)).save(any(Movie.class));
    }

    @Test
    void getMovieById_shouldReturnMovie_whenExists() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(sampleMovie));
        MovieResponse response = movieService.getMovieById(1L);
        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    void getMovieById_shouldThrow_whenNotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> movieService.getMovieById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getAllMovies_shouldReturnList() {
        when(movieRepository.findAll()).thenReturn(List.of(sampleMovie));
        assertThat(movieService.getAllMovies()).hasSize(1);
    }
}
