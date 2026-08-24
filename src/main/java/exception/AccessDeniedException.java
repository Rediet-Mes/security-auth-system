package com.example.security.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class AccessDeniedException extends RuntimeException {

    private String resource;
    private String permission;

    public AccessDeniedException(String message) {
        super(message);
    }

    public AccessDeniedException(String message, String resource) {
        super(message);
        this.resource = resource;
    }

    public AccessDeniedException(String message, String resource, String permission) {
        super(message);
        this.resource = resource;
        this.permission = permission;
    }

    public AccessDeniedException(String message, Throwable cause) {
        super(message, cause);
    }

    public String getResource() {
        return resource;
    }

    public String getPermission() {
        return permission;
    }

    @Override
    public String getMessage() {
        if (permission != null && resource != null) {
            return String.format("Access denied to %s. Required permission: %s", resource, permission);
        }
        return super.getMessage();
    }
}