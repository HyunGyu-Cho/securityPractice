package com.example.securityPractice.exception.JWT;

import lombok.Getter;
import lombok.extern.log4j.Log4j2;

@Log4j2
@Getter
public class JWTAuthenticationException extends RuntimeException{
    private final JwtErrorCode code;

    public JWTAuthenticationException(JwtErrorCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}
