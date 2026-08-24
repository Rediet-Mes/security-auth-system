package com.example.security.service;

import com.example.security.entity.RefreshToken;
import com.example.security.entity.User;
import com.example.security.repository.RefreshTokenRepository;
import com.example.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;  // ✅ ADD THIS IMPORT
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    @Value("${spring.security.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    @Transactional
    public RefreshToken createRefreshToken(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Revoke all existing refresh tokens for this user
        refreshTokenRepository.findByToken(username)
                .ifPresent(existingToken -> {
                    existingToken.setRevoked(true);
                    existingToken.setRevokedAt(LocalDateTime.now());
                    refreshTokenRepository.save(existingToken);
                });

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(generateToken());
        refreshToken.setUser(user);
        // ✅ FIXED: Use plus() with Duration
        refreshToken.setExpiryDate(LocalDateTime.now().plus(Duration.ofMillis(refreshTokenExpiration)));
        refreshToken.setRevoked(false);

        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public RefreshToken refresh(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (!refreshToken.isValid()) {
            if (refreshToken.getRevoked()) {
                revokeAllUserTokens(refreshToken.getUser().getUsername());
                throw new RuntimeException("Token reuse detected - all tokens revoked");
            }
            throw new RuntimeException("Refresh token is expired or revoked");
        }

        String newToken = generateToken();
        RefreshToken newRefreshToken = new RefreshToken();
        newRefreshToken.setToken(newToken);
        newRefreshToken.setUser(refreshToken.getUser());
        // ✅ FIXED: Use plus() with Duration
        newRefreshToken.setExpiryDate(LocalDateTime.now().plus(Duration.ofMillis(refreshTokenExpiration)));
        newRefreshToken.setRevoked(false);

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        return refreshTokenRepository.save(newRefreshToken);
    }

    @Transactional
    public void revokeAllUserTokens(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        refreshTokenRepository.findByToken(username)
                .ifPresent(token -> {
                    token.setRevoked(true);
                    token.setRevokedAt(LocalDateTime.now());
                    refreshTokenRepository.save(token);
                });
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken)
                .ifPresent(token -> {
                    token.setRevoked(true);
                    token.setRevokedAt(LocalDateTime.now());
                    refreshTokenRepository.save(token);
                });
    }

    private String generateToken() {
        return UUID.randomUUID().toString();
    }
}