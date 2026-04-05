package com.moviebooking.service;

import com.moviebooking.dto.request.ShowRequest;
import com.moviebooking.dto.response.SeatResponse;
import com.moviebooking.dto.response.ShowResponse;
import com.moviebooking.entity.*;
import com.moviebooking.exception.BadRequestException;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShowService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final SeatRepository seatRepository;
    private final ShowSeatRepository showSeatRepository;

    @Transactional
    public ShowResponse createShow(ShowRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie", request.getMovieId()));

        Theatre theatre = theatreRepository.findById(request.getTheatreId())
                .orElseThrow(() -> new ResourceNotFoundException("Theatre", request.getTheatreId()));

        if (movie.getStatus() == Movie.MovieStatus.ENDED) {
            throw new BadRequestException("Cannot create show for an ended movie");
        }

        Show show = Show.builder()
                .movie(movie)
                .theatre(theatre)
                .showTime(request.getShowTime())
                .ticketPrice(request.getTicketPrice())
                .status(Show.ShowStatus.SCHEDULED)
                .build();

        Show saved = showRepository.save(show);
        initializeShowSeats(saved, theatre);
        log.info("Show created for movie '{}' at {}", movie.getTitle(), request.getShowTime());
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ShowResponse> getAllShows() {
        return showRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ShowResponse> getShowsByMovie(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie", movieId);
        }
        return showRepository.findByMovieId(movieId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ShowResponse getShowById(Long id) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Show", id));
        return mapToResponse(show);
    }

    @Transactional(readOnly = true)
    public List<SeatResponse> getAvailableSeatsForShow(Long showId) {
        if (!showRepository.existsById(showId)) {
            throw new ResourceNotFoundException("Show", showId);
        }
        return showSeatRepository.findByShowId(showId).stream()
                .map(this::mapSeatToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ShowResponse> getUpcomingShowsByMovie(Long movieId) {
        return showRepository.findUpcomingShowsByMovie(movieId, LocalDateTime.now()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private void initializeShowSeats(Show show, Theatre theatre) {
        List<Seat> seats = seatRepository.findByTheatreId(theatre.getId());
        List<ShowSeat> showSeats = seats.stream()
                .map(seat -> ShowSeat.builder()
                        .show(show)
                        .seat(seat)
                        .status(ShowSeat.SeatStatus.AVAILABLE)
                        .build())
                .collect(Collectors.toList());
        showSeatRepository.saveAll(showSeats);
    }

    private ShowResponse mapToResponse(Show show) {
        long availableCount = showSeatRepository
                .findByShowIdAndStatus(show.getId(), ShowSeat.SeatStatus.AVAILABLE)
                .size();

        return ShowResponse.builder()
                .id(show.getId())
                .movieId(show.getMovie().getId())
                .movieTitle(show.getMovie().getTitle())
                .theatreId(show.getTheatre().getId())
                .theatreName(show.getTheatre().getName())
                .theatreCity(show.getTheatre().getCity())
                .showTime(show.getShowTime())
                .ticketPrice(show.getTicketPrice())
                .status(show.getStatus())
                .availableSeats((int) availableCount)
                .build();
    }

    private SeatResponse mapSeatToResponse(ShowSeat showSeat) {
        Seat seat = showSeat.getSeat();
        return SeatResponse.builder()
                .seatId(seat.getId())
                .showSeatId(showSeat.getId())
                .rowNumber(seat.getRowNumber())
                .seatNumber(seat.getSeatNumber())
                .seatCode(seat.getSeatCode())
                .seatType(seat.getSeatType())
                .status(showSeat.getStatus())
                .build();
    }
}
