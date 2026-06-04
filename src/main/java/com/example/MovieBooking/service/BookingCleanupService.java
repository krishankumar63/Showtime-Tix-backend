package com.example.MovieBooking.service;

import com.example.MovieBooking.entity.Booking;
import com.example.MovieBooking.entity.type.BookingStatus;
import com.example.MovieBooking.entity.type.SeatStatus;
import com.example.MovieBooking.repository.BookingRepository;
import com.example.MovieBooking.repository.ShowSeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingCleanupService {

    private final BookingRepository bookingRepository;
    private final ShowSeatRepository showSeatRepository;

    //for Bookings which are stuck on PENDING for more than 5 minutes
    // - mark it expired
    // - make these ShowSeat associated AVAILABLE again
    //@Scheduled(fixedRate = 60000) // Every 1 minute
    @Transactional
    public void cleanupExpiredBookings() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(5);

        List<Booking> expiredBookings = bookingRepository
                .findByBookingStatusAndBookingTimeBefore(BookingStatus.PENDING, threshold);

        if (!expiredBookings.isEmpty()) {
            List<Long> bookingIds = expiredBookings.stream()
                    .map(Booking::getId)
                    .toList();

            // Release all seats associated with these Booking IDs
            //uss booking sa related to ShowSeats hai unko fir sa AVAILABLE kr do
            showSeatRepository.releaseSeatsByBookingIds(bookingIds);

            // Mark the Bookings as EXPIRED
            bookingRepository.expirePendingBookings(threshold);

            log.info("Cleanup Complete: Expired {} bookings and released associated seats.", bookingIds.size());
        }
    }
}