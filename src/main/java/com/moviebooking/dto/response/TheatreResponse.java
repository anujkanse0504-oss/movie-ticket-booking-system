package com.moviebooking.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TheatreResponse {
    private Long id;
    private String name;
    private String location;
    private String city;
    private Integer totalSeats;
}
