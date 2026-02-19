package com.example.securityPractice.service;

public interface RefreshTokenService {

    void store(String email, String jti, long minutes);

    boolean validate(String email, String jti);

    void rotate(String email, String newJti, long minutes);

    void delete(String email);

}
