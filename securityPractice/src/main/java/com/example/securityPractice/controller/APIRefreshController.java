package com.example.securityPractice.controller;

import com.example.securityPractice.exception.JWT.JWTAuthenticationException;
import com.example.securityPractice.service.RefreshTokenService;
import com.example.securityPractice.util.JWTUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class APIRefreshController {

    private final JWTUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

    @Value("${app.cookie.secure:false}")
    private boolean secureCookie;

    @PostMapping("/refresh")
    public Map<String, Object> refresh(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response
    ) {

        if (refreshToken == null || refreshToken.isBlank()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return Map.of("error", "REFRESH_TOKEN_MISSING");
        }

        try {
            Claims claims = jwtUtil.validateRefreshToken(refreshToken);

            String email = claims.get("email", String.class);
            String jti = claims.getId();

            if (!refreshTokenService.validate(email, jti)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                clearRefreshCookie(response);
                return Map.of("error", "INVALID_REFRESH");
            }

            Map<String, Object> claimMap = buildBaseClaims(claims);
            String newAccess = jwtUtil.generateAccessToken(claimMap);

            boolean rotated = false;
            if (shouldRotate(claims)) {
                String newRefresh = jwtUtil.generateRefreshToken(claimMap);
                Claims newRefreshClaims = jwtUtil.validateRefreshToken(newRefresh);
                String newJti = newRefreshClaims.getId();

                long refreshMinutes = jwtUtil.getRefreshExpirationMinutes();
                refreshTokenService.rotate(email, newJti, refreshMinutes);
                setRefreshCookie(response, newRefresh, refreshMinutes);
                rotated = true;
            }

            return Map.of(
                    "accessToken", newAccess,
                    "refreshRotated", rotated
            );

        } catch (JWTAuthenticationException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            clearRefreshCookie(response);
            if ("TOKEN_EXPIRED".equals(e.getCode().name())) {
                return Map.of("error", "REFRESH_EXPIRED");
            }
            return Map.of("error", "REFRESH_INVALID");
        }
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response
    ) {
        clearRefreshCookie(response);

        if (refreshToken == null || refreshToken.isBlank()) {
            return Map.of("ok", true);
        }

        try {
            Claims claims = jwtUtil.validateRefreshToken(refreshToken);
            String email = claims.get("email", String.class);
            refreshTokenService.delete(email);
        } catch (Exception ignored) {
            // no-op
        }

        return Map.of("ok", true);
    }

    private Map<String, Object> buildBaseClaims(Claims claims) {
        Map<String, Object> base = new HashMap<>();
        base.put("email", claims.get("email", String.class));
        base.put("nickname", claims.get("nickname", String.class));
        base.put("social", claims.get("social", Boolean.class));
        base.put("roleNames", claims.get("roleNames", List.class));
        return base;
    }

    private void clearRefreshCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("refreshToken", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookie);
        cookie.setPath("/api/auth");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    private void setRefreshCookie(HttpServletResponse response, String refreshToken, long refreshMinutes) {
        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookie);
        cookie.setPath("/api/auth");
        cookie.setMaxAge((int) (refreshMinutes * 60));
        response.addCookie(cookie);
    }

    private boolean shouldRotate(Claims claims) {
        if (claims.getIssuedAt() == null || claims.getExpiration() == null) {
            return false;
        }

        long now = System.currentTimeMillis();
        long iat = claims.getIssuedAt().getTime();
        long exp = claims.getExpiration().getTime();

        long lifetime = Math.max(0, exp - iat);
        long remaining = Math.max(0, exp - now);

        return lifetime > 0 && remaining <= (long) (lifetime * 0.20);
    }
}
