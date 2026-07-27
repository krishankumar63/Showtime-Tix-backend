package com.example.MovieBooking.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

@Service
public class CookieService {

    @Value("${app.jwt-expiration-milliseconds:900000}")
    private long jwtAccessExpirationMs; // Access token expiration (ms)

    @Value("${app.jwt-refresh-expiration-milliseconds:2592000000}")
    private long jwtRefreshExpirationMs; // Refresh token expiration (ms)

    public ResponseCookie createAccessTokenCookie(String token) {
        return ResponseCookie.from("accessToken", token)
                .httpOnly(true)
                // Must be true for Cross-Site (Vercel -> Render)
                .secure(true)
                .path("/")
                // maxAge expects seconds, JWT expiration is in milliseconds
                .maxAge(jwtAccessExpirationMs / 1000)
                // Required for cross-domain cookies
                .sameSite("None")
                .build();
    }

    public ResponseCookie createRefreshTokenCookie(String token) {
        return ResponseCookie.from("refreshToken", token)
                .httpOnly(true)
                // Must be true for Cross-Site (Vercel -> Render)
                .secure(true)
                .path("/")
                // maxAge expects seconds, JWT expiration is in milliseconds
                .maxAge(jwtRefreshExpirationMs / 1000)
                // Required for cross-domain cookies
                .sameSite("None")
                .build();
    }

    public ResponseCookie deleteCookie(String name) {
        return ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(0) // Expire immediately
                .sameSite("None")
                .build();
    }
}