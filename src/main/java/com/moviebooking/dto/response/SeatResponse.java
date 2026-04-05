package com.moviebooking.dto.response;

import com.moviebooking.entity.Seat;
import com.moviebooking.entity.ShowSeat;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SeatResponse {
    private Long seatId;
    private Long showSeatId;
    private String rowNumber;
    private Integer seatNumber;
    private String seatCode;
    private Seat.SeatType seatType;
    private ShowSeat.SeatStatus status;
}
