package com.moviebooking.dto.response;

import com.moviebooking.entity.Movie;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class MovieResponse {
    private Long id;
    private String title;
    private String description;
    private String genre;
    private Integer durationMinutes;
    private String language;
    private String rating;
    private Movie.MovieStatus status;
    private LocalDateTime createdAt;
}
