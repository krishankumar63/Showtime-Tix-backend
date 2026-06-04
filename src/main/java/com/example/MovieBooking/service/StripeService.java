package com.example.MovieBooking.service;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class StripeService {

    @Value("${stripe.api.key}")
    private String secretKey;

    @PostConstruct
    public void init() {
        // Initialize the Stripe SDK with your secret key
        Stripe.apiKey = secretKey;
    }


     //Creates a PaymentIntent in Stripe with the specified amount, currency, and booking ID.
     // this Intent object is received in createBooking method and Intent ID , secret key is extracted from it
    public PaymentIntent createPaymentIntent(BigDecimal amount, String currency, String bookingId) throws StripeException {
        // Stripe expects amounts in the smallest currency unit, so we will convert it by multiplying
        long amountInSmallestUnit = amount.multiply(new BigDecimal(100)).longValue();

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInSmallestUnit)
                .setCurrency(currency)
                .putMetadata("booking_id", bookingId)
                .build();

        return PaymentIntent.create(params); //Makes HTTPS request to Stripe servers
    }
}