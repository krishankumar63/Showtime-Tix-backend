package com.example.MovieBooking.ExceptionHandeling;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SeatAlreadyBookedException.class)
    public ResponseEntity<ErrorDetailsDto> handleSeatAlreadyBooked(
            SeatAlreadyBookedException ex,
            WebRequest request) {

        log.warn("Seat already booked: {}", ex.getMessage());

        ErrorDetailsDto errorDetails = new ErrorDetailsDto(
                LocalDateTime.now(),
                ex.getMessage(),
                request.getDescription(false)
        );

        return new ResponseEntity<>(errorDetails, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(PaymentInitializationException.class)
    public ResponseEntity<ErrorDetailsDto> handlePaymentFailed(
            PaymentInitializationException ex,
            WebRequest request) {

        log.error("Payment initialization failed: {}", ex.getMessage(), ex);

        ErrorDetailsDto errorDetails = new ErrorDetailsDto(
                LocalDateTime.now(),
                ex.getMessage(),
                request.getDescription(false)
        );

        return new ResponseEntity<>(errorDetails, HttpStatus.PAYMENT_REQUIRED);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorDetailsDto> handleUsernameNotFoundException(
            UsernameNotFoundException exception,
            WebRequest webRequest) {

        log.warn("Username not found: {}", exception.getMessage());

        ErrorDetailsDto errorDetails = new ErrorDetailsDto(
                LocalDateTime.now(),
                exception.getMessage(),
                webRequest.getDescription(false)
        );

        return new ResponseEntity<>(errorDetails, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(OAuth2UserException.class)
    public ResponseEntity<ErrorDetailsDto> handleOAuth2UserException(
            OAuth2UserException exception,
            WebRequest webRequest) {

        log.warn("OAuth2 user exception: {}", exception.getMessage());

        ErrorDetailsDto errorDetails = new ErrorDetailsDto(
                LocalDateTime.now(),
                exception.getMessage(),
                webRequest.getDescription(false)
        );

        return new ResponseEntity<>(errorDetails, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDetailsDto> handleAccessDeniedException(
            AccessDeniedException exception,
            WebRequest webRequest) {

        log.warn("Access denied: {}", exception.getMessage());

        ErrorDetailsDto errorDetails = new ErrorDetailsDto(
                LocalDateTime.now(),
                "You do not have permission to access this resource.",
                webRequest.getDescription(false)
        );

        return new ResponseEntity<>(errorDetails, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorDetailsDto> handleResponseStatusException(
            ResponseStatusException ex,
            WebRequest request) {

        log.warn("ResponseStatusException: {}", ex.getReason());

        ErrorDetailsDto errorDetails = new ErrorDetailsDto(
                LocalDateTime.now(),
                ex.getReason(),
                request.getDescription(false)
        );

        return new ResponseEntity<>(errorDetails, ex.getStatusCode()); // respects 401, 404, etc.
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorDetailsDto> handleRuntimeException(
            RuntimeException exception,
            WebRequest webRequest) {

        log.error("Runtime exception occurred: {}", exception.getMessage(), exception);

        ErrorDetailsDto errorDetails = new ErrorDetailsDto(
                LocalDateTime.now(),
                exception.getMessage(),
                webRequest.getDescription(false)
        );

        return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetailsDto> handleGlobalException(
            Exception exception,
            WebRequest webRequest) {

        log.error("Unhandled exception occurred", exception);

        ErrorDetailsDto errorDetails = new ErrorDetailsDto(
                LocalDateTime.now(),
                "An internal server error occurred.",
                webRequest.getDescription(false)
        );

        return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}