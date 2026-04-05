package com.moviebooking.service;

import com.moviebooking.dto.request.TheatreRequest;
import com.moviebooking.dto.response.TheatreResponse;
import com.moviebooking.entity.Seat;
import com.moviebooking.entity.Theatre;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.repository.SeatRepository;
import com.moviebooking.repository.TheatreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TheatreService {

    private final TheatreRepository theatreRepository;
    private final SeatRepository seatRepository;

    @Transactional
    public TheatreResponse addTheatre(TheatreRequest request) {
        Theatre theatre = Theatre.builder()
                .name(request.getName())
                .location(request.getLocation())
                .city(request.getCity())
                .totalSeats(request.getTotalSeats())
                .build();

        Theatre saved = theatreRepository.save(theatre);
        generateSeatsForTheatre(saved);
        log.info("Theatre created: {} with {} seats", saved.getName(), saved.getTotalSeats());
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TheatreResponse> getAllTheatres() {
        return theatreRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TheatreResponse getTheatreById(Long id) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre", id));
        return mapToResponse(theatre);
    }

    @Transactional(readOnly = true)
    public List<TheatreResponse> getTheatresByCity(String city) {
        return theatreRepository.findByCityIgnoreCase(city).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private void generateSeatsForTheatre(Theatre theatre) {
        int totalSeats = theatre.getTotalSeats();
        int seatsPerRow = 10;
        String[] rows = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J"};

        List<Seat> seats = new ArrayList<>();
        int seatCount = 0;

        for (String row : rows) {
            if (seatCount >= totalSeats) break;
            for (int num = 1; num <= seatsPerRow; num++) {
                if (seatCount >= totalSeats) break;

                Seat.SeatType type;
                if (row.equals("A") || row.equals("B")) {
                    type = Seat.SeatType.VIP;
                } else if (row.equals("C") || row.equals("D")) {
                    type = Seat.SeatType.PREMIUM;
                } else {
                    type = Seat.SeatType.NORMAL;
                }

                seats.add(Seat.builder()
                        .theatre(theatre)
                        .rowNumber(row)
                        .seatNumber(num)
                        .seatType(type)
                        .build());
                seatCount++;
            }
        }
        seatRepository.saveAll(seats);
    }

    private TheatreResponse mapToResponse(Theatre theatre) {
        return TheatreResponse.builder()
                .id(theatre.getId())
                .name(theatre.getName())
                .location(theatre.getLocation())
                .city(theatre.getCity())
                .totalSeats(theatre.getTotalSeats())
                .build();
    }
}
