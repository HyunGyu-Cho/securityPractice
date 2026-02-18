package com.example.securityPractice.controller;

import com.example.securityPractice.service.RefreshTokenService;
import com.example.securityPractice.util.JWTAuthenticationException;
import com.example.securityPractice.util.JWTUtil;
import com.example.securityPractice.util.JwtErrorCode;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class APIRefreshController {

    private final JWTUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/refresh")
    public Map<String, String> refresh(@CookieValue(name="refreshToken") String refreshToken) {

        Claims claims = jwtUtil.validateToken(refreshToken);

        String email = claims.get("email", String.class);
        String jti = claims.getId();

        if(!refreshTokenService.validate(email, jti)) {
            throw new RuntimeException("Invalid Refresh");
        }

        Map<String, Object> claimMap = new HashMap<>(claims);

        String newAccess = jwtUtil.generateAccessToken(claimMap);

        return Map.of("accessToken", newAccess);
    }
}
