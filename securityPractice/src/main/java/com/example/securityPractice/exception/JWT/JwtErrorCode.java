package com.example.securityPractice.exception.JWT;

import org.springframework.http.HttpStatus;

public enum JwtErrorCode {

    TOKEN_MISSING(HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID_SIGNATURE(HttpStatus.UNAUTHORIZED),
    TOKEN_MALFORMED(HttpStatus.UNAUTHORIZED),
    TOKEN_UNSUPPORTED(HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED);

    private final HttpStatus status;

    JwtErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}