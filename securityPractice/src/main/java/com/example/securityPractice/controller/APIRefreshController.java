package com.example.securityPractice.controller;

import com.example.securityPractice.common.dto.ApiResponse;
import com.example.securityPractice.common.error.BusinessException;
import com.example.securityPractice.service.RefreshTokenService;
import com.example.securityPractice.util.JWTUtil;
import com.example.securityPractice.util.RefreshCookieWriter;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @Value("${app.cookie.secure:true}")
    private boolean secureCookie;

    @Value("${app.cookie.same-site:Strict}")
    private String sameSite;

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response
    ) {

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("REFRESH_TOKEN_MISSING", "Refresh token is missing."));
        }

        try {
            Claims claims = jwtUtil.validateRefreshToken(refreshToken);

            String email = claims.get("email", String.class);
            String jti = claims.getId();

            if (!refreshTokenService.validate(email, jti)) {
                clearRefreshCookie(response);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("INVALID_REFRESH", "Refresh token is invalid."));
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

            return ResponseEntity.ok(Map.of("accessToken", newAccess, "refreshRotated", rotated));

        } catch (BusinessException e) {
            clearRefreshCookie(response);
            if ("TOKEN_EXPIRED".equals(e.getErrorCode().getCode())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("REFRESH_EXPIRED", "Refresh token is expired."));
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("REFRESH_INVALID", "Refresh token is invalid."));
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
        RefreshCookieWriter.clear(response, secureCookie, sameSite);
    }

    private void setRefreshCookie(HttpServletResponse response, String refreshToken, long refreshMinutes) {
        RefreshCookieWriter.write(response, refreshToken, refreshMinutes, secureCookie, sameSite);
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
