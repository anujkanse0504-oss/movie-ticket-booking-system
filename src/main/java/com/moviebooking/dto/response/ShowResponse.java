package com.moviebooking.dto.response;

import com.moviebooking.entity.Show;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ShowResponse {
    private Long id;
    private Long movieId;
    private String movieTitle;
    private Long theatreId;
    private String theatreName;
    private String theatreCity;
    private LocalDateTime showTime;
    private BigDecimal ticketPrice;
    private Show.ShowStatus status;
    private Integer availableSeats;
}
