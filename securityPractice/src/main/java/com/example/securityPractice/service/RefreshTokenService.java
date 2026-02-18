package com.example.securityPractice.service;

public interface RefreshTokenService {
    void store(String email, String jti, long expirationMinutes);
    boolean validate(String email, String jti);
    void rotate(String email, String newJti, long expirationMinutes);
    void delete(String email);
}
