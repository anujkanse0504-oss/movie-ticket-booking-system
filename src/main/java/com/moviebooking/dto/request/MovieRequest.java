package com.moviebooking.dto.request;

import com.moviebooking.entity.Movie;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class MovieRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Genre is required")
    private String genre;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer durationMinutes;

    @NotBlank(message = "Language is required")
    private String language;

    @NotBlank(message = "Rating is required")
    private String rating;

    @NotNull(message = "Status is required")
    private Movie.MovieStatus status;
}
