package com.example.securityPractice.controller;

import com.example.securityPractice.util.JWTAuthenticationException;
import com.example.securityPractice.util.JwtErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@Log4j2
public class APIRefreshController {
    @RequestMapping("/api/auth/refresh")
    /*public Map<String, Object> refresh(@RequestHeader("Authorization")String authHeader, String refreshToken) {
        if(refreshToken==null || refreshToken.isBlank()) {
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_MISSING, "Refresh Token is null", null);
        }
    }*/

    public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken =
    }
}
