package com.moviebooking.controller;

import com.moviebooking.dto.request.ShowRequest;
import com.moviebooking.dto.response.ApiResponse;
import com.moviebooking.dto.response.SeatResponse;
import com.moviebooking.dto.response.ShowResponse;
import com.moviebooking.service.ShowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
public class ShowController {

    private final ShowService showService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ShowResponse>> createShow(@Valid @RequestBody ShowRequest request) {
        ShowResponse show = showService.createShow(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Show created successfully", show));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ShowResponse>>> getShows(
            @RequestParam(required = false) Long movieId) {
        List<ShowResponse> shows = (movieId != null)
                ? showService.getShowsByMovie(movieId)
                : showService.getAllShows();
        return ResponseEntity.ok(ApiResponse.success("Shows retrieved", shows));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ShowResponse>> getShowById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Show retrieved", showService.getShowById(id)));
    }

    @GetMapping("/{id}/seats")
    public ResponseEntity<ApiResponse<List<SeatResponse>>> getSeatsForShow(@PathVariable Long id) {
        List<SeatResponse> seats = showService.getAvailableSeatsForShow(id);
        return ResponseEntity.ok(ApiResponse.success("Seats retrieved", seats));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<ShowResponse>>> getUpcomingShows(
            @RequestParam Long movieId) {
        List<ShowResponse> shows = showService.getUpcomingShowsByMovie(movieId);
        return ResponseEntity.ok(ApiResponse.success("Upcoming shows retrieved", shows));
    }
}
