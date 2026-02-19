package com.example.securityPractice.exception;

import com.example.securityPractice.exception.Signup.SignupErrorCode;
import com.example.securityPractice.exception.Signup.SignupException;
import lombok.extern.log4j.Log4j2;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Log4j2
public class GlobalExceptionHandler {

    @ExceptionHandler(SignupException.class)
    public ResponseEntity<?> handleSignupException(SignupException e) {

        SignupErrorCode code = e.getErrorCode();

        return ResponseEntity
                .status(code.getStatus())
                .body(Map.of(
                        "timestamp", LocalDateTime.now(),
                        "status", code.getStatus().value(),
                        "error", code.name(),
                        "message", code.getMessage()
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException e) {
        String detail = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        return ResponseEntity
                .status(SignupErrorCode.INVALID_REQUEST.getStatus())
                .body(Map.of(
                        "timestamp", LocalDateTime.now(),
                        "status", SignupErrorCode.INVALID_REQUEST.getStatus().value(),
                        "error", SignupErrorCode.INVALID_REQUEST.name(),
                        "message", detail.isBlank() ? SignupErrorCode.INVALID_REQUEST.getMessage() : detail
                ));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrity(DataIntegrityViolationException e) {

        return ResponseEntity
                .status(SignupErrorCode.EMAIL_ALREADY_EXISTS.getStatus())
                .body(Map.of(
                        "timestamp", LocalDateTime.now(),
                        "status", SignupErrorCode.EMAIL_ALREADY_EXISTS.getStatus().value(),
                        "error", SignupErrorCode.EMAIL_ALREADY_EXISTS.name(),
                        "message", SignupErrorCode.EMAIL_ALREADY_EXISTS.getMessage()
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception e) {

        log.error("Unhandled exception", e);

        return ResponseEntity
                .status(SignupErrorCode.INTERNAL_ERROR.getStatus())
                .body(Map.of(
                        "timestamp", LocalDateTime.now(),
                        "status", SignupErrorCode.INTERNAL_ERROR.getStatus().value(),
                        "error", SignupErrorCode.INTERNAL_ERROR.name(),
                        "message", SignupErrorCode.INTERNAL_ERROR.getMessage()
                ));
    }
}
