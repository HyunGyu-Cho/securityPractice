package com.example.securityPractice.util;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;

import java.time.Duration;

public final class RefreshCookieWriter {

    private static final String COOKIE_NAME = "refreshToken";
    private static final String COOKIE_PATH = "/api/auth";

    private RefreshCookieWriter() {
    }

    public static void write(HttpServletResponse response, String token, long refreshMinutes,
                             boolean secureCookie, String sameSite) {
        ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, token)
                .httpOnly(true)
                .secure(secureCookie)
                .path(COOKIE_PATH)
                .maxAge(Duration.ofMinutes(refreshMinutes))
                .sameSite(sameSite)
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    public static void clear(HttpServletResponse response, boolean secureCookie, String sameSite) {
        ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, "")
                .httpOnly(true)
                .secure(secureCookie)
                .path(COOKIE_PATH)
                .maxAge(Duration.ZERO)
                .sameSite(sameSite)
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }
}
