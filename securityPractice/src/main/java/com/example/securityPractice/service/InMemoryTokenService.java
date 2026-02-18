package com.example.securityPractice.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InMemoryTokenService implements RefreshTokenService{

    private final Map<String, String> store = new ConcurrentHashMap<>();

    @Override
    public void store(String email, String jti, long expirationMinutes) {
        store.put(email, jti);
    }

    @Override
    public boolean validate(String email, String jti) {
        return jti.equals(store.get(email));
    }

    @Override
    public void rotate(String email, String newJti, long expirationMinutes) {
        store.put(email, newJti);
    }

    @Override
    public void delete(String email) {
        store.remove(email);
    }
}
