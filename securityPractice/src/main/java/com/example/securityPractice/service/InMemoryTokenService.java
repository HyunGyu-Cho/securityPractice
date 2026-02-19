package com.example.securityPractice.service;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Profile;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Profile("inmemory-token")
public class InMemoryTokenService implements RefreshTokenService {

    private static class RefreshInfo {
        String jti;
        long expiration; // epoch millis

        RefreshInfo(String jti, long expiration) {
            this.jti = jti;
            this.expiration = expiration;
        }
    }

    private final Map<String, RefreshInfo> store = new ConcurrentHashMap<>();

    @Override
    public void store(String email, String jti, long minutes) {
        long exp = Instant.now().plusSeconds(minutes * 60).toEpochMilli();
        store.put(email, new RefreshInfo(jti, exp));
    }

    @Override
    public boolean validate(String email, String jti) {
        RefreshInfo info = store.get(email);
        if (info == null) return false;

        if (!info.jti.equals(jti)) return false;

        if (Instant.now().toEpochMilli() > info.expiration) {
            store.remove(email);
            return false;
        }

        return true;
    }

    @Override
    public void rotate(String email, String newJti, long minutes) {
        long exp = Instant.now().plusSeconds(minutes * 60).toEpochMilli();
        store.put(email, new RefreshInfo(newJti, exp));
    }

    @Override
    public void delete(String email) {
        store.remove(email);
    }
}
