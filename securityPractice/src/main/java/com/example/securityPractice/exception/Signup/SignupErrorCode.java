package com.example.securityPractice.exception.Signup;

import org.springframework.http.HttpStatus;

public enum SignupErrorCode {

    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "Email is already registered."),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "Invalid signup request."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Server error while processing signup.");

    private final HttpStatus status;
    private final String message;

    SignupErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
