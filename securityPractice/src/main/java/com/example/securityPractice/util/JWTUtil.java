package com.example.securityPractice.util;

import com.example.securityPractice.exception.JWT.JWTAuthenticationException;
import com.example.securityPractice.exception.JWT.JwtErrorCode;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Log4j2
@Component
public class JWTUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.access-expiration}")
    private long accessExpiration; // minutes

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration; // minutes

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(Map<String, Object> claims) {
        return generateToken(claims, accessExpiration, "access", false);
    }

    public String generateRefreshToken(Map<String, Object> claims) {
        return generateToken(claims, refreshExpiration, "refresh", true);
    }

    private String generateToken(Map<String, Object> claims, long minutes,
                                 String type, boolean includeJti) {

        JwtBuilder builder = Jwts.builder()
                .setClaims(claims)
                .setHeaderParam("typ", "JWT")
                .claim("tokenType", type)
                .setIssuedAt(new Date())
                .setExpiration(Date.from(Instant.now().plus(minutes, ChronoUnit.MINUTES)))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256);

        if (includeJti) {
            builder.setId(UUID.randomUUID().toString());
        }

        return builder.compact();
    }


    public Claims validateToken(String token) {
        if (token == null || token.isBlank()) {
            throw new JWTAuthenticationException(
                    JwtErrorCode.TOKEN_MISSING,
                    "Token is missing",
                    null
            );
        }

        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

        } catch (ExpiredJwtException e) {
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_EXPIRED, "Token expired", e);

        } catch (SecurityException | SignatureException e) {
            // 서명 불일치
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_INVALID_SIGNATURE, "Invalid signature", e);

        } catch (MalformedJwtException e) {
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_MALFORMED, "Malformed token", e);

        } catch (UnsupportedJwtException e) {
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_UNSUPPORTED, "Unsupported token", e);

        } catch (IllegalArgumentException e) {
            // 토큰 문자열이 이상한 경우(예: null/empty/공백 외에도 파싱 불가)
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_INVALID, "Invalid token", e);

        } catch (JwtException e) {
            // 그 외 JJWT 예외는 일괄 INVALID
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_INVALID, "Invalid token", e);
        }
    }
}

