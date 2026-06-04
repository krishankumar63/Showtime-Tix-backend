package com.example.MovieBooking.ExceptionHandeling;

public class SeatAlreadyBookedException extends RuntimeException{
    public SeatAlreadyBookedException(String message) {
        super(message);
    }
}
