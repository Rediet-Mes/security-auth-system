package com.example.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            log.info("===== Request Log =====");
            log.info("Method: {}", request.getMethod());
            log.info("URI: {}", request.getRequestURI());
            log.info("Status: {}", response.getStatus());
            log.info("Duration: {} ms", duration);
            log.info("Client IP: {}", request.getRemoteAddr());

            // Log failed logins
            if (response.getStatus() == 401) {
                log.warn("Unauthorized access attempt to: {}", request.getRequestURI());
            }

            if (response.getStatus() == 403) {
                log.warn("Forbidden access attempt to: {} by user: {}",
                        request.getRequestURI(),
                        SecurityContextHolder.getContext().getAuthentication() != null ?
                                SecurityContextHolder.getContext().getAuthentication().getName() : "anonymous");
            }

            log.info("===== End Request =====");
        }
    }
}