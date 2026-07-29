package com.example.MovieBooking.service;

import com.example.MovieBooking.dto.OmdbDetailDto;
import com.example.MovieBooking.dto.OmdbSearchResponse;
import com.example.MovieBooking.dto.OmdbSearchResult;
import com.example.MovieBooking.dto.requestDto.MovieRequestDto;
import com.example.MovieBooking.dto.responseDto.MovieResponseDto;
import com.example.MovieBooking.entity.Movie;
import com.example.MovieBooking.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final ModelMapper modelMapper;
    private final RestTemplate restTemplate;

    @Value("${omdb.api.key}")
    private String apiKey;

    public List<OmdbSearchResult> searchOmdb(String title) {
        String url = "http://www.omdbapi.com/?apikey=" + apiKey + "&s=" + title;
        OmdbSearchResponse response = restTemplate.getForObject(url, OmdbSearchResponse.class);
        return (response != null && response.getSearchResults() != null)
                ? response.getSearchResults() : List.of();
    }

    @Transactional
    @CacheEvict(cacheNames = "movies", allEntries = true)
    public MovieResponseDto importMovieByImdbId(String imdbId) {
        String url = "http://www.omdbapi.com/?apikey=" + apiKey + "&i=" + imdbId + "&plot=full";
        OmdbDetailDto detail = restTemplate.getForObject(url, OmdbDetailDto.class);

        if (detail == null || detail.getTitle() == null) {
            throw new RuntimeException("Movie not found on OMDb for ID: " + imdbId);
        }

        //to convert details object form omdb to movie entity
        Movie movie = new Movie();
        movie.setTitle(detail.getTitle());
        movie.setPlot(detail.getPlot());
        movie.setRating(detail.getImdbRating());
        movie.setGenre(detail.getGenre());
        movie.setLanguage(detail.getLanguage());
        movie.setPosterUrl(detail.getPoster());
        movie.setDirector(detail.getDirector());
        movie.setActors(detail.getActors());
        movie.setDuration(detail.getRuntime()); // Storing as String "148 min"

        Movie savedMovie = movieRepository.save(movie);
        //now converting entity movie into movieDto
        return convertToDto(savedMovie);
    }

    @Transactional
    @CacheEvict(cacheNames = "movies", allEntries = true)
    public MovieResponseDto addMovie(MovieRequestDto dto) {

        if (dto.getTitle() == null || dto.getLanguage() == null ||
                dto.getGenre() == null || dto.getDuration() == null) {
            throw new RuntimeException("Required fields missing");
        }

        Movie movie = modelMapper.map(dto, Movie.class);

        Movie savedMovie = movieRepository.save(movie);

        return convertToDto(savedMovie);
    }

    @Cacheable(cacheNames = "movies", key = "'all-movies'")
    public List<MovieResponseDto> getAllMovies() {
        List<Movie> movies = movieRepository.findAll();
        return movies.stream()
                .map(this::convertToDto)
                .toList();
    }

    @Cacheable(cacheNames = "movies", key = "'all-active-shows'")
    public List<MovieResponseDto> getAllMoviesWithActiveShows() {
        //only fetch movies that have at least one active show
        List<Movie> movies = movieRepository.findMoviesWithActiveShows();
        return movies.stream()
                .map(this::convertToDto)
                .toList();
    }

    @Cacheable(cacheNames = "movies", key = "'genre-' + #genre")
    public List<MovieResponseDto> getMoviesByGenre(String genre) {
        List<Movie> movies = movieRepository.findByGenre(genre)
                .orElseThrow(() -> new RuntimeException("No movies found for genre: " + genre));
        return movies.stream().map(this::convertToDto).toList();
    }

    @Cacheable(cacheNames = "movies", key = "'lang-' + #language")
    public List<MovieResponseDto> getMoviesByLanguage(String language) {
        List<Movie> movies = movieRepository.findByLanguage(language)
                .orElseThrow(() -> new RuntimeException("No movies found for language: " + language));
        return movies.stream().map(this::convertToDto).toList();
    }

    @Cacheable(cacheNames = "movies", key = "'search-' + #title")
    public List<MovieResponseDto> searchMovies(String title) {
        log.info("Searching movies with title containing: {}", title);

        return movieRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @CacheEvict(cacheNames = "movies", allEntries = true)
    public void deleteMovie(Long id) {
        movieRepository.deleteById(id);
    }

    @Cacheable(cacheNames = "movies", key = "'id-' + #id")
    public MovieResponseDto getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found with id: " + id));
        return convertToDto(movie);
    }

    // helper function
    private MovieResponseDto convertToDto(Movie movie) {
        MovieResponseDto dto = new MovieResponseDto();
        dto.setId(movie.getId());
        dto.setTitle(movie.getTitle());
        dto.setPlot(movie.getPlot());
        dto.setRating(movie.getRating());
        dto.setLanguage(movie.getLanguage());
        dto.setGenre(movie.getGenre());
        dto.setDuration(movie.getDuration());
        dto.setPosterUrl(movie.getPosterUrl());
        dto.setDirector(movie.getDirector());
        dto.setActors(movie.getActors());
        return dto;
    }
}