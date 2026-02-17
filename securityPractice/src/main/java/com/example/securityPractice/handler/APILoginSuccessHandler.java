package com.example.securityPractice.handler;

import com.example.securityPractice.dto.MemberDTO;
import com.example.securityPractice.util.JWTUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.rmi.ServerException;
import java.util.Map;

@RequiredArgsConstructor
@Log4j2
public class APILoginSuccessHandler implements AuthenticationSuccessHandler {
    private final RefreshTokenService refreshTokenService;
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServerException {
        log.info("----------------");
        log.info(authentication);
        log.info("----------------");

        MemberDTO memberDTO = (MemberDTO) authentication.getPrincipal();

        Map<String, Object> claims = memberDTO.getClaims();
        String accessToken = JWTUtil.generateAccessToken(claims, 10);

        JWTUtil.RefreshTokenBundle bundle = JWTUtil.generateRefreshToken(claims, 60*24);
        refreshTokenService.store(memberDTO.getEmail(), bundle.jti(), 60*24);

        // ✅ refresh를 HttpOnly 쿠키로 저장
        Cookie refreshCookie = new Cookie("refreshToken", bundle.token());
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(true); // HTTPS에서만 전송 (로컬 개발이면 false로)
        refreshCookie.setPath("/");    // refresh 엔드포인트만 쓰려면 "/api/auth"로 좁혀도 됨
        refreshCookie.setMaxAge(24 * 60 * 60);
        // SameSite 설정은 Cookie API로 직접 못 하는 경우가 있어 헤더로 세팅하는 방법도 아래에 덧붙임

        response.addCookie(refreshCookie);

        response.setStatus(200);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        ObjectMapper om = new ObjectMapper();
        om.writeValue(response.getWriter(), Map.of(
                "accessToken", accessToken,
                "user", Map.of(
                        "email", memberDTO.getEmail(),
                        "nickname", memberDTO.getNickname(),
                        "roleNames", memberDTO.getRoleNames()
                )
        ));

        /* String refreshToken = JWTUtil.generateRefreshToken(claims, 60*24);
        claims.put("accessToken", accessToken);
        claims.put("refreshToken", refreshToken);

        ObjectMapper om = new ObjectMapper();
        response.setContentType("application/json; charset=UTF-8");
        om.writeValue(response.getWriter(), claims);*/
    }
}
