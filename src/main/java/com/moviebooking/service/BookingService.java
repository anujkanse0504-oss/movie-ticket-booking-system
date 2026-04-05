package com.moviebooking.service;

import com.moviebooking.dto.request.BookingRequest;
import com.moviebooking.dto.request.PaymentRequest;
import com.moviebooking.dto.response.BookingResponse;
import com.moviebooking.entity.*;
import com.moviebooking.exception.BadRequestException;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.exception.SeatNotAvailableException;
import com.moviebooking.repository.*;
import com.moviebooking.util.BookingReferenceGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;
    private final BookingReferenceGenerator referenceGenerator;

    /**
     * Books seats atomically with SERIALIZABLE isolation and pessimistic locking.
     * This prevents double booking even under heavy concurrent load.
     *
     * Strategy:
     * 1. Acquire PESSIMISTIC_WRITE locks on the requested ShowSeats
     * 2. Verify all are still AVAILABLE (fail-fast if any are taken)
     * 3. Mark them BOOKED atomically within the same transaction
     * 4. Persist the Booking and BookingSeat records
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public BookingResponse bookSeats(Long userId, BookingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new ResourceNotFoundException("Show", request.getShowId()));

        if (show.getStatus() != Show.ShowStatus.SCHEDULED) {
            throw new BadRequestException("Show is not available for booking. Status: " + show.getStatus());
        }

        // Fetch show seats corresponding to the requested seat IDs
        List<ShowSeat> requestedShowSeats = showSeatRepository
                .findByShowIdAndSeatIdIn(request.getShowId(), request.getSeatIds());

        if (requestedShowSeats.size() != request.getSeatIds().size()) {
            throw new BadRequestException("One or more seat IDs are invalid for this show");
        }

        List<Long> showSeatIds = requestedShowSeats.stream()
                .map(ShowSeat::getId)
                .collect(Collectors.toList());

        // Acquire pessimistic write locks and re-fetch with lock
        List<ShowSeat> lockedSeats = showSeatRepository.findAvailableSeatsWithLock(showSeatIds);

        if (lockedSeats.size() != request.getSeatIds().size()) {
            List<String> unavailableCodes = requestedShowSeats.stream()
                    .filter(ss -> ss.getStatus() != ShowSeat.SeatStatus.AVAILABLE)
                    .map(ss -> ss.getSeat().getSeatCode())
                    .collect(Collectors.toList());
            throw new SeatNotAvailableException(
                    "Seats are no longer available: " + String.join(", ", unavailableCodes));
        }

        // Mark all seats as BOOKED atomically
        lockedSeats.forEach(seat -> seat.setStatus(ShowSeat.SeatStatus.BOOKED));
        showSeatRepository.saveAll(lockedSeats);

        // Calculate total
        BigDecimal totalAmount = show.getTicketPrice()
                .multiply(BigDecimal.valueOf(request.getSeatIds().size()));

        // Create booking
        Booking booking = Booking.builder()
                .user(user)
                .show(show)
                .bookingReference(referenceGenerator.generate())
                .totalAmount(totalAmount)
                .bookingStatus(Booking.BookingStatus.CONFIRMED)
                .paymentStatus(Booking.PaymentStatus.PENDING)
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        // Create booking seat mappings
        List<BookingSeat> bookingSeats = lockedSeats.stream()
                .map(showSeat -> BookingSeat.builder()
                        .booking(savedBooking)
                        .showSeat(showSeat)
                        .build())
                .collect(Collectors.toList());

        savedBooking.setBookedSeats(bookingSeats);
        bookingRepository.save(savedBooking);

        log.info("Booking confirmed: {} for user: {} seats: {}",
                savedBooking.getBookingReference(), user.getEmail(), request.getSeatIds().size());

        return mapToResponse(savedBooking, lockedSeats);
    }

    @Transactional
    public BookingResponse processPayment(PaymentRequest request) {
        Booking booking = bookingRepository.findByBookingReference(request.getBookingReference())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found: " + request.getBookingReference()));

        if (booking.getPaymentStatus() == Booking.PaymentStatus.PAID) {
            throw new BadRequestException("Booking is already paid");
        }

        // Simulate payment processing
        boolean paymentSuccess = simulatePayment(request.getPaymentMethod(), booking.getTotalAmount());

        if (paymentSuccess) {
            booking.setPaymentStatus(Booking.PaymentStatus.PAID);
            log.info("Payment successful for booking: {}", booking.getBookingReference());
        } else {
            booking.setPaymentStatus(Booking.PaymentStatus.FAILED);
            booking.setBookingStatus(Booking.BookingStatus.CANCELLED);
            // Release the seats back to AVAILABLE
            releaseSeats(booking);
            log.warn("Payment failed for booking: {}", booking.getBookingReference());
        }

        Booking updated = bookingRepository.save(booking);
        return mapToResponse(updated, getShowSeatsForBooking(updated));
    }

    @Transactional
    public BookingResponse cancelBooking(String bookingReference, Long userId) {
        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingReference));

        if (!booking.getUser().getId().equals(userId)) {
            throw new BadRequestException("You are not authorized to cancel this booking");
        }

        if (booking.getBookingStatus() == Booking.BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking is already cancelled");
        }

        booking.setBookingStatus(Booking.BookingStatus.CANCELLED);

        if (booking.getPaymentStatus() == Booking.PaymentStatus.PAID) {
            booking.setPaymentStatus(Booking.PaymentStatus.REFUNDED);
        }

        releaseSeats(booking);
        Booking updated = bookingRepository.save(booking);
        log.info("Booking cancelled: {}", bookingReference);
        return mapToResponse(updated, getShowSeatsForBooking(updated));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getUserBookings(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        List<Booking> bookings = bookingRepository.findUserBookingHistory(userId);
        return bookings.stream()
                .map(b -> mapToResponse(b, getShowSeatsForBooking(b)))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingByReference(String reference) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + reference));
        return mapToResponse(booking, getShowSeatsForBooking(booking));
    }

    private void releaseSeats(Booking booking) {
        if (booking.getBookedSeats() != null) {
            booking.getBookedSeats().forEach(bookingSeat -> {
                ShowSeat showSeat = bookingSeat.getShowSeat();
                showSeat.setStatus(ShowSeat.SeatStatus.AVAILABLE);
                showSeatRepository.save(showSeat);
            });
        }
    }

    private List<ShowSeat> getShowSeatsForBooking(Booking booking) {
        if (booking.getBookedSeats() == null) return List.of();
        return booking.getBookedSeats().stream()
                .map(BookingSeat::getShowSeat)
                .collect(Collectors.toList());
    }

    private boolean simulatePayment(String paymentMethod, BigDecimal amount) {
        // Real implementation would call payment gateway (Stripe, Razorpay, etc.)
        return true;
    }

    private BookingResponse mapToResponse(Booking booking, List<ShowSeat> showSeats) {
        List<String> seatCodes = showSeats.stream()
                .map(ss -> ss.getSeat().getSeatCode())
                .collect(Collectors.toList());

        return BookingResponse.builder()
                .id(booking.getId())
                .bookingReference(booking.getBookingReference())
                .userId(booking.getUser().getId())
                .userName(booking.getUser().getName())
                .showId(booking.getShow().getId())
                .movieTitle(booking.getShow().getMovie().getTitle())
                .theatreName(booking.getShow().getTheatre().getName())
                .showTime(booking.getShow().getShowTime())
                .seatCodes(seatCodes)
                .totalAmount(booking.getTotalAmount())
                .bookingStatus(booking.getBookingStatus())
                .paymentStatus(booking.getPaymentStatus())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}
