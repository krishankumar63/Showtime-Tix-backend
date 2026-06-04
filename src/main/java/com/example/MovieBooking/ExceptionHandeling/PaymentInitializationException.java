package com.example.MovieBooking.ExceptionHandeling;

public class PaymentInitializationException extends RuntimeException{
    public PaymentInitializationException(String message) {
        super(message);
    }
}
