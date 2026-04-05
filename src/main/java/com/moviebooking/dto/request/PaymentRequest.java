package com.moviebooking.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PaymentRequest {
    @NotBlank(message = "Booking reference is required")
    private String bookingReference;

    @NotBlank(message = "Payment method is required")
    private String paymentMethod;
}
