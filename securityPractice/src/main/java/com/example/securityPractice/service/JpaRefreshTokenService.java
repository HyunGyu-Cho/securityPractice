package com.example.securityPractice.service;

import com.example.securityPractice.entity.RefreshToken;
import com.example.securityPractice.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Primary
@RequiredArgsConstructor
public class JpaRefreshTokenService implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    @Transactional
    public void store(String email, String jti, long minutes) {
        RefreshToken token = RefreshToken.builder()
                .email(email)
                .jti(jti)
                .expiresAt(Instant.now().plusSeconds(minutes * 60))
                .build();
        refreshTokenRepository.save(token);
    }

    @Override
    @Transactional
    public boolean validate(String email, String jti) {
        return refreshTokenRepository.findById(email)
                .map(saved -> {
                    if (!saved.getJti().equals(jti)) {
                        return false;
                    }
                    if (!saved.getExpiresAt().isAfter(Instant.now())) {
                        refreshTokenRepository.deleteById(email);
                        return false;
                    }
                    return true;
                })
                .orElse(false);
    }

    @Override
    @Transactional
    public void rotate(String email, String newJti, long minutes) {
        store(email, newJti, minutes);
    }

    @Override
    @Transactional
    public void delete(String email) {
        refreshTokenRepository.deleteById(email);
    }
}
