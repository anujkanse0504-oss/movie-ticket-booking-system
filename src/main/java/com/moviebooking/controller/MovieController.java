package com.moviebooking.controller;

import com.moviebooking.dto.request.MovieRequest;
import com.moviebooking.dto.response.ApiResponse;
import com.moviebooking.dto.response.MovieResponse;
import com.moviebooking.entity.Movie;
import com.moviebooking.service.MovieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;


    @PostMapping
    public ResponseEntity<ApiResponse<MovieResponse>> addMovie(@Valid @RequestBody MovieRequest request) {
        MovieResponse movie = movieService.addMovie(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Movie added successfully", movie));
    }


    @GetMapping
    public ResponseEntity<ApiResponse<List<MovieResponse>>> getAllMovies(
            @RequestParam(required = false) Movie.MovieStatus status,
            @RequestParam(required = false) String title) {

        List<MovieResponse> movies;

        if (status != null) {
            movies = movieService.getMoviesByStatus(status);
        } else if (title != null && !title.isBlank()) {
            movies = movieService.searchMoviesByTitle(title);
        } else {
            movies = movieService.getAllMovies();
        }

        return ResponseEntity.ok(ApiResponse.success("Movies retrieved", movies));
    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MovieResponse>> getMovieById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Movie retrieved", movieService.getMovieById(id))
        );
    }


    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MovieResponse>> updateMovie(
            @PathVariable Long id,
            @Valid @RequestBody MovieRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success("Movie updated", movieService.updateMovie(id, request))
        );
    }
}