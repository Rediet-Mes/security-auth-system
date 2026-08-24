package com.example.security.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class TokenExpiredException extends RuntimeException {

    private String token;
    private String tokenType;

    public TokenExpiredException(String message) {
        super(message);
    }

    public TokenExpiredException(String token, String tokenType) {
        super(String.format("%s token has expired: %s", tokenType, token));
        this.token = token;
        this.tokenType = tokenType;
    }

    public TokenExpiredException(String message, Throwable cause) {
        super(message, cause);
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    @Override
    public String getMessage() {
        if (tokenType != null) {
            return String.format("%s token has expired. Please refresh your token.", tokenType);
        }
        return super.getMessage();
    }
}