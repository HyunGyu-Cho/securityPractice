package com.example.securityPractice.handler;

import com.example.securityPractice.dto.MemberDTO;
import com.example.securityPractice.service.RefreshTokenService;
import com.example.securityPractice.util.JWTUtil;
import com.example.securityPractice.util.RefreshCookieWriter;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;
import java.util.Map;

@RequiredArgsConstructor
public class APILoginSuccessHandler implements AuthenticationSuccessHandler {

    private final JWTUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final boolean secureCookie;
    private final String sameSite;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        MemberDTO memberDTO = (MemberDTO) authentication.getPrincipal();

        Map<String, Object> claims = memberDTO.getClaims();

        String accessToken = jwtUtil.generateAccessToken(claims);
        String refreshToken = jwtUtil.generateRefreshToken(claims);

        Claims refreshClaims = jwtUtil.validateRefreshToken(refreshToken);
        String jti = refreshClaims.getId();

        long refreshMinutes = jwtUtil.getRefreshExpirationMinutes();
        refreshTokenService.store(memberDTO.getEmail(), jti, refreshMinutes);

        RefreshCookieWriter.write(response, refreshToken, refreshMinutes, secureCookie, sameSite);

        //프론트엔드로 보냄과 동시에 서버가 직접 응답 바디를 쓰는 코드
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"accessToken\":\"" + accessToken + "\"}");
    }
}
