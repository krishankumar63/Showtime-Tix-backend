package com.example.MovieBooking.repository;

import com.example.MovieBooking.entity.ShowSeat;
import com.example.MovieBooking.entity.type.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShowSeatRepository extends JpaRepository<ShowSeat,Long> {


    List<ShowSeat> findByShowId(Long showId);

    /**
     * 2. THE MISSING METHOD
     * Checks if any seat for a specific show is already "BOOKED".
     * This prevents deleting a show that people have already paid for.
     */
    boolean existsByShowIdAndStatus(Long showId, SeatStatus status);


    @Modifying
    @Query("UPDATE ShowSeat s SET s.status = 'AVAILABLE', s.booking = null " +
            "WHERE s.booking.id IN :bookingIds")
    void releaseSeatsByBookingIds(@Param("bookingIds") List<Long> bookingIds);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ShowSeat s WHERE s.id = :id")
    Optional<ShowSeat> findByIdAndLock(@Param("id") Long id);

    List<ShowSeat> findByBookingId(Long id);


    @Transactional
    @Modifying
    @Query("DELETE FROM ShowSeat ss WHERE ss.show.screen.id = :screenId")
    void deleteByShowScreenId(@Param("screenId") Long screenId);
}
