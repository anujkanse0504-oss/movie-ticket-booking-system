package com.moviebooking.controller;

import com.moviebooking.dto.request.TheatreRequest;
import com.moviebooking.dto.response.ApiResponse;
import com.moviebooking.dto.response.TheatreResponse;
import com.moviebooking.service.TheatreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres")
@RequiredArgsConstructor
public class TheatreController {

    private final TheatreService theatreService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TheatreResponse>> addTheatre(@Valid @RequestBody TheatreRequest request) {
        TheatreResponse theatre = theatreService.addTheatre(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Theatre created successfully", theatre));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TheatreResponse>>> getAllTheatres(
            @RequestParam(required = false) String city) {
        List<TheatreResponse> theatres = (city != null && !city.isBlank())
                ? theatreService.getTheatresByCity(city)
                : theatreService.getAllTheatres();
        return ResponseEntity.ok(ApiResponse.success("Theatres retrieved", theatres));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TheatreResponse>> getTheatreById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Theatre retrieved", theatreService.getTheatreById(id)));
    }
}
