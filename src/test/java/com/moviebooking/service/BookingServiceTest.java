package com.moviebooking.service;

import com.moviebooking.dto.request.BookingRequest;
import com.moviebooking.dto.response.BookingResponse;
import com.moviebooking.entity.*;
import com.moviebooking.exception.SeatNotAvailableException;
import com.moviebooking.repository.*;
import com.moviebooking.util.BookingReferenceGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private ShowRepository showRepository;
    @Mock private ShowSeatRepository showSeatRepository;
    @Mock private UserRepository userRepository;
    @Mock private BookingReferenceGenerator referenceGenerator;

    @InjectMocks
    private BookingService bookingService;

    private User testUser;
    private Movie testMovie;
    private Theatre testTheatre;
    private Show testShow;
    private Seat testSeat;
    private ShowSeat testShowSeat;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).name("John Doe")
                .email("john@example.com").role(User.Role.USER).build();
        testMovie = Movie.builder().id(1L).title("Inception")
                .status(Movie.MovieStatus.NOW_SHOWING).build();
        testTheatre = Theatre.builder().id(1L).name("PVR Cinemas")
                .city("Mumbai").totalSeats(100).build();
        testShow = Show.builder().id(1L).movie(testMovie).theatre(testTheatre)
                .showTime(LocalDateTime.now().plusDays(1))
                .ticketPrice(new BigDecimal("250.00"))
                .status(Show.ShowStatus.SCHEDULED).build();
        testSeat = Seat.builder().id(1L).theatre(testTheatre)
                .rowNumber("A").seatNumber(1).seatType(Seat.SeatType.VIP).build();
        testShowSeat = ShowSeat.builder().id(1L).show(testShow)
                .seat(testSeat).status(ShowSeat.SeatStatus.AVAILABLE).build();
    }

    @Test
    void bookSeats_shouldSucceed_whenSeatsAvailable() {
        BookingRequest request = new BookingRequest();
        request.setShowId(1L);
        request.setSeatIds(List.of(1L));

        Booking savedBooking = Booking.builder()
                .id(1L).user(testUser).show(testShow)
                .bookingReference("BK202401011200ABC123")
                .totalAmount(new BigDecimal("250.00"))
                .bookingStatus(Booking.BookingStatus.CONFIRMED)
                .paymentStatus(Booking.PaymentStatus.PENDING)
                .bookedSeats(new ArrayList<>()).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(showRepository.findById(1L)).thenReturn(Optional.of(testShow));
        when(showSeatRepository.findByShowIdAndSeatIdIn(1L, List.of(1L))).thenReturn(List.of(testShowSeat));
        when(showSeatRepository.findAvailableSeatsWithLock(List.of(1L))).thenReturn(List.of(testShowSeat));
        when(referenceGenerator.generate()).thenReturn("BK202401011200ABC123");
        when(bookingRepository.save(any())).thenReturn(savedBooking);

        BookingResponse response = bookingService.bookSeats(1L, request);

        assertThat(response.getBookingReference()).isEqualTo("BK202401011200ABC123");
        assertThat(testShowSeat.getStatus()).isEqualTo(ShowSeat.SeatStatus.BOOKED);
    }

    @Test
    void bookSeats_shouldThrow_whenSeatsUnavailable() {
        BookingRequest request = new BookingRequest();
        request.setShowId(1L);
        request.setSeatIds(List.of(1L));

        testShowSeat.setStatus(ShowSeat.SeatStatus.BOOKED);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(showRepository.findById(1L)).thenReturn(Optional.of(testShow));
        when(showSeatRepository.findByShowIdAndSeatIdIn(1L, List.of(1L))).thenReturn(List.of(testShowSeat));
        when(showSeatRepository.findAvailableSeatsWithLock(any())).thenReturn(List.of());

        assertThatThrownBy(() -> bookingService.bookSeats(1L, request))
                .isInstanceOf(SeatNotAvailableException.class);
    }
}
