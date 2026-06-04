package com.example.MovieBooking.repository;

import com.example.MovieBooking.entity.Movie;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

     Optional<List<Movie>> findByGenre(String genre);

     Optional<List<Movie>> findByLanguage(String language);

    List<Movie> findByTitleContainingIgnoreCase(String title);

    // Fetch only movies that have active shows scheduled from the current time onwards
    @Query("SELECT DISTINCT m FROM Movie m INNER JOIN Show s ON s.movie.id = m.id WHERE s.startTime > :now")
    List<Movie> findMoviesWithActiveShows(@Param("now") LocalDateTime now);

}
