package com.example.MovieBooking.service;

import com.example.MovieBooking.dto.requestDto.SeatRequestDto;
import com.example.MovieBooking.dto.responseDto.SeatResponseDto; // ⚡ Ensure this import exists
import com.example.MovieBooking.entity.Screen;
import com.example.MovieBooking.entity.Seat;
import com.example.MovieBooking.repository.ScreenRepository;
import com.example.MovieBooking.repository.SeatRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SeatService {

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private ScreenRepository screenRepository;

    @Transactional
    public String addSeats(SeatRequestDto requestDto) {
        // first check if screen exists
        Screen screen = screenRepository.findById(requestDto.getScreenId())
                .orElseThrow(() -> new RuntimeException("Screen not found"));

        // map dto to entity
        List<Seat> seatsToSave = requestDto.getSeats().stream()
                .map(seatInfo -> {
                    Seat seat = new Seat();
                    seat.setScreen(screen);
                    seat.setSeatNumber(seatInfo.getSeatNumber());
                    seat.setSeatType(seatInfo.getSeatType());
                    return seat;
                })
                .toList();

        seatRepository.saveAll(seatsToSave);
        return "Added " + seatsToSave.size() + " seats to screen " + screen.getName();
    }


    public List<SeatResponseDto> getSeatsByScreen(Long screenId) {
        // fetch seats entiti from db
        log.info("Fetching seats for screen id: {}", screenId);
        List<Seat> seats = seatRepository.findByScreenId(screenId);

        return seats.stream().map(seat -> {
            SeatResponseDto dto = new SeatResponseDto();
            dto.setId(seat.getId());
            dto.setSeatNumber(seat.getSeatNumber());
            dto.setSeatType(seat.getSeatType());
            return dto;
        }).toList();
    }

    @Transactional
    public void clearSeatsByScreen(Long screenId) {
        log.info("Clearing seats for screen id: {}", screenId);
        seatRepository.deleteByScreenId(screenId);
    }
}