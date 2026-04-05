package com.moviebooking.controller;

import com.moviebooking.dto.request.BookingRequest;
import com.moviebooking.dto.request.PaymentRequest;
import com.moviebooking.dto.response.ApiResponse;
import com.moviebooking.dto.response.BookingResponse;
import com.moviebooking.repository.UserRepository;
import com.moviebooking.security.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.moviebooking.service.BookingService;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> bookSeats(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody BookingRequest request) {

        Long userId = resolveUserId(userDetails);
        BookingResponse booking = bookingService.bookSeats(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Seats booked successfully", booking));
    }

    @PostMapping("/payment")
    public ResponseEntity<ApiResponse<BookingResponse>> processPayment(
            @Valid @RequestBody PaymentRequest request) {
        BookingResponse booking = bookingService.processPayment(request);
        return ResponseEntity.ok(ApiResponse.success("Payment processed", booking));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getUserBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success("Bookings retrieved", bookingService.getUserBookings(userId)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getMyBookings(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = resolveUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success("Your bookings retrieved", bookingService.getUserBookings(userId)));
    }

    @GetMapping("/{reference}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingByReference(@PathVariable String reference) {
        return ResponseEntity.ok(ApiResponse.success("Booking retrieved", bookingService.getBookingByReference(reference)));
    }

    @DeleteMapping("/{reference}/cancel")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
            @PathVariable String reference,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = resolveUserId(userDetails);
        BookingResponse booking = bookingService.cancelBooking(reference, userId);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled", booking));
    }

    private Long resolveUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new com.moviebooking.exception.ResourceNotFoundException("User not found"))
                .getId();
    }
}
