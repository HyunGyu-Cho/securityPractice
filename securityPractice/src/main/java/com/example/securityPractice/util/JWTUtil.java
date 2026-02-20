package com.example.securityPractice.util;

import com.example.securityPractice.common.error.BusinessException;
import com.example.securityPractice.common.error.ErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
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

    public long getRefreshExpirationMinutes() {
        return refreshExpiration;
    }

    public long getAccessExpirationMinutes() {
        return accessExpiration;
    }

    public Claims validateAccessToken(String token) {
        Claims claims = validateToken(token);
        validateTokenType(claims, "access");
        return claims;
    }

    public Claims validateRefreshToken(String token) {
        Claims claims = validateToken(token);
        validateTokenType(claims, "refresh");
        return claims;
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

    private void validateTokenType(Claims claims, String expectedType) {
        String actualType = claims.get("tokenType", String.class);
        if (!expectedType.equals(actualType)) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
    }

    public Claims validateToken(String token) {
        if (token == null || token.isBlank()) {
            throw new BusinessException(ErrorCode.TOKEN_MISSING);
        }

        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

        } catch (ExpiredJwtException e) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);

        } catch (SecurityException e) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID_SIGNATURE);

        } catch (MalformedJwtException e) {
            throw new BusinessException(ErrorCode.TOKEN_MALFORMED);

        } catch (UnsupportedJwtException e) {
            throw new BusinessException(ErrorCode.TOKEN_UNSUPPORTED);

        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);

        } catch (JwtException e) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
    }
}
