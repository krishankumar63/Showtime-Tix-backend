package com.example.MovieBooking.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie; // Added for cookie handling
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Slf4j
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserDetailsService userDetailsService;
    private final HandlerExceptionResolver resolver;

    public JwtAuthFilter(JwtTokenProvider tokenProvider,
                         UserDetailsService userDetailsService,
                         @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {

            // fetches token from Cookie
            String token = getJwtFromRequest(request);
            // Log whether token was found or not
            if (token == null) {
                log.warn("No JWT token found in cookies for request: {}", request.getRequestURI());
            } else {
                log.info("JWT token found in cookies for request: {}", request.getRequestURI());
            }

            if (StringUtils.hasText(token) && tokenProvider.validateToken(token)) {
                // Token is valid, set authentication in context
                //extract username from token
                String username = tokenProvider.getUsername(token);
                //extract user details from database using username , why doing database call for each request?
                //because we need to get the latest user details and authorities from database for each request, in case user roles or permissions have changed since the token was issued.
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // for every request we need to create an authentication token to fill security context
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }

            filterChain.doFilter(request, response);

        } catch (Exception ex) {
            resolver.resolveException(request, response, null, ex);
        }
    }

    /**
     * Extracts the JWT from either the "accessToken" cookie or the Authorization header.
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        // 1. Try to get the token from Cookies (Primary for Web ,Potman testing)
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("accessToken".equals(cookie.getName())) { // Must match your CookieService name
                    return cookie.getValue();
                }
            }
        }

        // 2. Fallback: Try to get from Authorization Header (to support multiple clients like mobile apps, etc.)
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        return null;
    }
}