package com.example.securityPractice.exception;

import com.example.securityPractice.exception.Signup.SignupErrorCode;
import com.example.securityPractice.exception.Signup.SignupException;
import lombok.extern.log4j.Log4j2;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
@Log4j2
public class GlobalExceptionHandler {

    // 회원가입 비즈니스 예외 처리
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

    // DB 제약조건 위반 (중복 등)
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

    // 기타 예외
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