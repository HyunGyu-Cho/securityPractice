package com.example.securityPractice.controller;

import com.example.securityPractice.service.RefreshTokenService;
import com.example.securityPractice.util.JWTUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class APIRefreshController {

    private final JWTUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

    /**
     * Refresh Token 쿠키를 검증하고, Access Token을 재발급한다.
     * - Refresh가 "촉박"하면 Refresh도 회전(재발급)해서 쿠키로 다시 내려준다.
     */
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
            Claims claims = jwtUtil.validateToken(refreshToken);

            String email = claims.get("email", String.class);
            String jti = claims.getId();

            // 서버 저장소(jti)와 대조해서 "회전/폐기"된 refresh인지 확인
            if (!refreshTokenService.validate(email, jti)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                clearRefreshCookie(response);
                return Map.of("error", "INVALID_REFRESH");
            }

            // Access Token 재발급
            Map<String, Object> claimMap = new HashMap<>(claims);
            String newAccess = jwtUtil.generateAccessToken(claimMap);

            // Refresh Token 회전(촉박하면 재발급)
            boolean rotated = false;
            if (shouldRotate(claims)) {
                String newRefresh = jwtUtil.generateRefreshToken(claimMap);
                Claims newRefreshClaims = jwtUtil.validateToken(newRefresh);
                String newJti = newRefreshClaims.getId();

                refreshTokenService.rotate(email, newJti, 60L);
                setRefreshCookie(response, newRefresh);
                rotated = true;
            }

            return Map.of(
                    "accessToken", newAccess,
                    "refreshRotated", rotated
            );

        } catch (ExpiredJwtException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            clearRefreshCookie(response);
            return Map.of("error", "REFRESH_EXPIRED");
        } catch (JwtException | IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            clearRefreshCookie(response);
            return Map.of("error", "REFRESH_INVALID");
        }
    }

    /**
     * 로그아웃
     * - 서버 저장소의 refresh(jti) 폐기
     * - refresh 쿠키 제거
     *
     * 로그아웃은 멱등(Idempotent)하게 동작: 토큰이 깨졌거나 만료여도 200 OK
     */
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
            Claims claims = jwtUtil.validateToken(refreshToken);
            String email = claims.get("email", String.class);
            refreshTokenService.delete(email);
        } catch (Exception ignored) {
            // intentionally ignore
        }

        return Map.of("ok", true);
    }

    /**
     * refreshToken 쿠키(Path=/api/auth)에 맞춰 삭제
     */
    private void clearRefreshCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("refreshToken", "");
        cookie.setHttpOnly(true);
        cookie.setPath("/api/auth");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    private void setRefreshCookie(HttpServletResponse response, String refreshToken) {
        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setPath("/api/auth");
        cookie.setMaxAge(60 * 60); // 1 hour (APILoginSuccessHandler와 동일)
        response.addCookie(cookie);
    }

    /**
     * "촉박하면 회전" 정책
     * - 남은 시간이 전체 수명의 20% 이하이면 회전
     *   (예: 60분짜리면 12분 이하 남았을 때)
     */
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
