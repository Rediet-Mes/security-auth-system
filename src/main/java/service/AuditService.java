package com.example.security.service;

import com.example.security.entity.User;
import com.example.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final UserRepository userRepository;

    /**
     * Log a security event
     */
    public void logSecurityEvent(String eventType, String username, String details) {
        log.info("SECURITY EVENT: {} | User: {} | Details: {} | Timestamp: {}",
                eventType, username, details, LocalDateTime.now());
    }

    /**
     * Log a successful login
     */
    public void logSuccessfulLogin(String username) {
        log.info("LOGIN SUCCESS: User '{}' logged in successfully at {}", username, LocalDateTime.now());
        updateLastLogin(username);
    }

    /**
     * Log a failed login attempt
     */
    public void logFailedLogin(String username, String reason) {
        log.warn("LOGIN FAILED: User '{}' failed to login. Reason: {} | Timestamp: {}",
                username, reason, LocalDateTime.now());
    }

    /**
     * Log a logout
     */
    public void logLogout(String username) {
        log.info("LOGOUT: User '{}' logged out at {}", username, LocalDateTime.now());
    }

    /**
     * Log unauthorized access attempt
     */
    public void logUnauthorizedAccess(String username, String path, String method) {
        log.warn("UNAUTHORIZED ACCESS: User '{}' attempted to access {} {} at {}",
                username, method, path, LocalDateTime.now());
    }

    /**
     * Log token refresh
     */
    public void logTokenRefresh(String username) {
        log.info("TOKEN REFRESH: User '{}' refreshed their token at {}", username, LocalDateTime.now());
    }

    /**
     * Log account lock
     */
    public void logAccountLocked(String username, int failedAttempts) {
        log.warn("ACCOUNT LOCKED: User '{}' has been locked due to {} failed login attempts at {}",
                username, failedAttempts, LocalDateTime.now());
    }

    /**
     * Log account unlocked
     */
    public void logAccountUnlocked(String username) {
        log.info("ACCOUNT UNLOCKED: User '{}' has been unlocked at {}", username, LocalDateTime.now());
    }

    /**
     * Log user creation
     */
    public void logUserCreated(String username, String createdBy) {
        log.info("USER CREATED: User '{}' created by '{}' at {}", username, createdBy, LocalDateTime.now());
    }

    /**
     * Log user update
     */
    public void logUserUpdated(String username, String updatedBy) {
        log.info("USER UPDATED: User '{}' updated by '{}' at {}", username, updatedBy, LocalDateTime.now());
    }

    /**
     * Log user deletion
     */
    public void logUserDeleted(String username, String deletedBy) {
        log.warn("USER DELETED: User '{}' deleted by '{}' at {}", username, deletedBy, LocalDateTime.now());
    }

    /**
     * Log password change
     */
    public void logPasswordChanged(String username) {
        log.info("PASSWORD CHANGED: User '{}' changed their password at {}", username, LocalDateTime.now());
    }

    /**
     * Log role assignment
     */
    public void logRoleAssigned(String username, String role, String assignedBy) {
        log.info("ROLE ASSIGNED: User '{}' assigned role '{}' by '{}' at {}",
                username, role, assignedBy, LocalDateTime.now());
    }

    /**
     * Log permission check
     */
    public void logPermissionCheck(String username, String permission, boolean granted) {
        if (granted) {
            log.debug("PERMISSION GRANTED: User '{}' has permission '{}'", username, permission);
        } else {
            log.warn("PERMISSION DENIED: User '{}' denied permission '{}'", username, permission);
        }
    }

    /**
     * Get the current authenticated user's username
     */
    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "anonymous";
        }
        return authentication.getName();
    }

    /**
     * Update user's last login time
     */
    private void updateLastLogin(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
        });
    }

    /**
     * Log API request details
     */
    public void logApiRequest(String method, String path, String username, int statusCode) {
        log.info("API REQUEST: {} {} | User: {} | Status: {} | Timestamp: {}",
                method, path, username, statusCode, LocalDateTime.now());
    }

    /**
     * Log JWT token generation
     */
    public void logJwtGenerated(String username, String tokenType) {
        log.debug("JWT GENERATED: {} token generated for user '{}' at {}",
                tokenType, username, LocalDateTime.now());
    }

    /**
     * Log JWT token validation
     */
    public void logJwtValidated(String username, boolean valid) {
        if (valid) {
            log.debug("JWT VALID: Token for user '{}' is valid", username);
        } else {
            log.warn("JWT INVALID: Token for user '{}' is invalid", username);
        }
    }
}