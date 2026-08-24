package com.example.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    // Store request counts per client IP
    private final Map<String, RateLimitInfo> requestCounts = new ConcurrentHashMap<>();

    // Maximum requests allowed per minute
    private static final int MAX_REQUESTS_PER_MINUTE = 60;

    // Time window in milliseconds (1 minute)
    private static final long TIME_WINDOW_MS = 60000;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Skip rate limiting for certain paths
        String path = request.getRequestURI();
        if (path.startsWith("/auth/login") || path.startsWith("/auth/register")) {
            // Stricter limits for auth endpoints
            if (isRateLimited(request, 10)) {
                log.warn("Rate limit exceeded for auth endpoint: {} from IP: {}",
                        path, getClientIP(request));
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write("{\"success\":false,\"message\":\"Too many requests. Please try again later.\"}");
                return;
            }
        } else {
            // General rate limiting for other endpoints
            if (isRateLimited(request, MAX_REQUESTS_PER_MINUTE)) {
                log.warn("Rate limit exceeded for: {} from IP: {}",
                        path, getClientIP(request));
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write("{\"success\":false,\"message\":\"Too many requests. Please try again later.\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isRateLimited(HttpServletRequest request, int maxRequests) {
        String clientIP = getClientIP(request);
        RateLimitInfo info = requestCounts.get(clientIP);
        long currentTime = Instant.now().toEpochMilli();

        if (info == null) {
            // First request from this IP
            requestCounts.put(clientIP, new RateLimitInfo(1, currentTime));
            return false;
        }

        // Check if time window has expired
        if (currentTime - info.getWindowStart() > TIME_WINDOW_MS) {
            // Reset the counter for new window
            requestCounts.put(clientIP, new RateLimitInfo(1, currentTime));
            return false;
        }

        // Check if request count exceeds limit
        if (info.getCount() >= maxRequests) {
            return true; // Rate limited
        }

        // Increment the count
        info.incrementCount();
        requestCounts.put(clientIP, info);
        return false;
    }

    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // In case of multiple IPs, take the first one
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    // Inner class to track rate limit info
    private static class RateLimitInfo {
        private int count;
        private final long windowStart;

        public RateLimitInfo(int count, long windowStart) {
            this.count = count;
            this.windowStart = windowStart;
        }

        public int getCount() {
            return count;
        }

        public long getWindowStart() {
            return windowStart;
        }

        public void incrementCount() {
            this.count++;
        }
    }
}