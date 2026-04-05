package com.moviebooking.dto.response;

import com.moviebooking.entity.Booking;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class BookingResponse {
    private Long id;
    private String bookingReference;
    private Long userId;
    private String userName;
    private Long showId;
    private String movieTitle;
    private String theatreName;
    private LocalDateTime showTime;
    private List<String> seatCodes;
    private BigDecimal totalAmount;
    private Booking.BookingStatus bookingStatus;
    private Booking.PaymentStatus paymentStatus;
    private LocalDateTime createdAt;
}
