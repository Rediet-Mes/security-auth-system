package com.example.security.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class JwtService {

    @Value("${spring.security.jwt.secret}")
    private String secretKey;

    @Value("${spring.security.jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${spring.security.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    /**
     * Extract username from JWT token
     */
    public String extractUsername(String token) {
        try {
            String payload = decodePayload(token);
            return extractValue(payload, "sub");
        } catch (Exception e) {
            log.error("Error extracting username: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract expiration date from JWT token
     */
    public Date extractExpiration(String token) {
        try {
            String payload = decodePayload(token);
            String expStr = extractValue(payload, "exp");
            if (expStr != null) {
                return new Date(Long.parseLong(expStr));
            }
            return null;
        } catch (Exception e) {
            log.error("Error extracting expiration: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Decode the payload part of JWT
     */
    private String decodePayload(String token) {
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            throw new RuntimeException("Invalid token format");
        }
        return new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
    }

    /**
     * Extract a value from JSON string
     */
    private String extractValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int startIndex = json.indexOf(searchKey);
        if (startIndex == -1) return null;

        startIndex += searchKey.length();
        char firstChar = json.charAt(startIndex);

        if (firstChar == '"') {
            // String value
            startIndex++;
            int endIndex = json.indexOf("\"", startIndex);
            return json.substring(startIndex, endIndex);
        } else {
            // Number value
            int endIndex = startIndex;
            while (endIndex < json.length() && (Character.isDigit(json.charAt(endIndex)) || json.charAt(endIndex) == '.')) {
                endIndex++;
            }
            return json.substring(startIndex, endIndex);
        }
    }

    /**
     * Generate access token
     */
    public String generateAccessToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "ACCESS");
        claims.put("sub", userDetails.getUsername());
        claims.put("exp", System.currentTimeMillis() + accessTokenExpiration);
        claims.put("iat", System.currentTimeMillis());
        return createToken(claims);
    }

    /**
     * Generate refresh token
     */
    public String generateRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "REFRESH");
        claims.put("sub", userDetails.getUsername());
        claims.put("exp", System.currentTimeMillis() + refreshTokenExpiration);
        claims.put("iat", System.currentTimeMillis());
        return createToken(claims);
    }

    /**
     * Create JWT token
     */
    private String createToken(Map<String, Object> claims) {
        try {
            // Create header
            String header = Base64.getUrlEncoder().encodeToString(
                    "{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8)
            );

            // Create payload
            StringBuilder payloadBuilder = new StringBuilder();
            payloadBuilder.append("{");
            int count = 0;
            for (Map.Entry<String, Object> entry : claims.entrySet()) {
                if (count > 0) payloadBuilder.append(",");
                payloadBuilder.append("\"").append(entry.getKey()).append("\":");
                if (entry.getValue() instanceof String) {
                    payloadBuilder.append("\"").append(entry.getValue()).append("\"");
                } else {
                    payloadBuilder.append(entry.getValue());
                }
                count++;
            }
            payloadBuilder.append("}");

            String payload = Base64.getUrlEncoder().encodeToString(
                    payloadBuilder.toString().getBytes(StandardCharsets.UTF_8)
            );

            // Create signature
            String signatureInput = header + "." + payload;
            String signature = generateSignature(signatureInput);

            return header + "." + payload + "." + signature;

        } catch (Exception e) {
            log.error("Error creating token: {}", e.getMessage());
            throw new RuntimeException("Error creating JWT", e);
        }
    }

    /**
     * Generate HMAC-SHA256 signature
     */
    private String generateSignature(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((input + secretKey).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating signature", e);
        }
    }

    /**
     * Validate JWT token
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                log.warn("Invalid token format");
                return false;
            }

            // Verify signature
            String signatureInput = parts[0] + "." + parts[1];
            String expectedSignature = generateSignature(signatureInput);
            if (!parts[2].equals(expectedSignature)) {
                log.warn("Invalid token signature");
                return false;
            }

            // Extract username
            String username = extractUsername(token);
            if (username == null || !username.equals(userDetails.getUsername())) {
                log.warn("Username mismatch");
                return false;
            }

            // Check expiration
            Date expiration = extractExpiration(token);
            if (expiration == null || expiration.before(new Date())) {
                log.warn("Token expired");
                return false;
            }

            return true;

        } catch (Exception e) {
            log.error("Error validating token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Check if token is an access token
     */
    public Boolean isAccessToken(String token) {
        try {
            String payload = decodePayload(token);
            String type = extractValue(payload, "type");
            return "ACCESS".equals(type);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if token is a refresh token
     */
    public Boolean isRefreshToken(String token) {
        try {
            String payload = decodePayload(token);
            String type = extractValue(payload, "type");
            return "REFRESH".equals(type);
        } catch (Exception e) {
            return false;
        }
    }
}