package com.example.MovieBooking.service;

import com.example.MovieBooking.dto.requestDto.ScreenRequestDto;
import com.example.MovieBooking.dto.responseDto.ScreenResponseDto;
import com.example.MovieBooking.entity.Screen;
import com.example.MovieBooking.entity.Theater;
import com.example.MovieBooking.repository.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ScreenService {

    @Autowired
    private ScreenRepository screenRepository;
    @Autowired
    private ShowRepository showRepository;
    @Autowired
    private ShowSeatRepository showSeatRepository;
    @Autowired
    private SeatRepository seatRepository;
    @Autowired
    private TheaterRepository theaterRepository;
    @Autowired
    private ModelMapper modelMapper;

    @CacheEvict(cacheNames = "screens", allEntries = true)
    public ScreenResponseDto addScreen(ScreenRequestDto screenRequestDto) {

        Theater theater = theaterRepository.findById(screenRequestDto.getTheaterId())
                .orElseThrow(() -> new RuntimeException("Theater not found with id: " + screenRequestDto.getTheaterId()));


        Screen screen = new Screen();
        screen.setName(screenRequestDto.getName());
        screen.setScreenType(screenRequestDto.getScreenType());
        screen.setTheater(theater);

        Screen savedScreen = screenRepository.save(screen);

        return mapToScreenResponseDto(savedScreen);
    }

    @Cacheable(cacheNames = "screens", key = "'theater-' + #theaterId")
    public List<ScreenResponseDto> getScreensByTheater(Long theaterId) {

        List<Screen> screens = screenRepository.findByTheaterId(theaterId);

        return screens.stream()
                .map(this::mapToScreenResponseDto)
                .toList();
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "screens", allEntries = true),
            @CacheEvict(cacheNames = "shows", allEntries = true)
    })
    public void deleteScreen(Long id) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Screen not found"));

        // Safety Check: Are there any seats currently Booked
        if (showRepository.existsByScreenIdAndActiveBookings(id)) {
            throw new RuntimeException("Cannot delete screen: It has shows with active bookings or pending payments.");
        }

        // as we have cascade.ALL so we can delte screen directly
        screenRepository.delete(screen);
    }


    private ScreenResponseDto mapToScreenResponseDto(Screen screen) {
        // Use ModelMapper for the simple fields
        ScreenResponseDto dto = modelMapper.map(screen, ScreenResponseDto.class);

        // Manually set the flattened theaterName field
        dto.setTheaterName(screen.getTheater().getName());

        return dto;
    }
}