package com.example.securityPractice.util;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import lombok.extern.log4j.Log4j2;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Log4j2
public class JWTUtil {
    private static String key = "1234567890123456789012345678901234567890";

    /*public static String generateToken(Map<String,Object> valueMap, int min) {
        SecretKey key = null;
        try {
            key = Keys.hmacShaKeyFor(JWTUtil.key.getBytes(StandardCharsets.UTF_8));
        } catch(Exception e) {
            throw new RuntimeException(e.getMessage());
        }

        String jwtStr = Jwts.builder()
                .setHeader(Map.of("typ", "JWT"))
                .setClaims(valueMap)
                .setIssuedAt(Date.from(ZonedDateTime.now().toInstant()))
                .setExpiration(Date.from(ZonedDateTime.now().plusMinutes(min).toInstant()))
                .signWith(key)
                .compact();

        return jwtStr;
    }*/

    public static String generateAccessToken(Map<String, Object> claims, int minutes) {
        SecretKey key = Keys.hmacShaKeyFor(JWTUtil.key.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .setHeader(Map.of("typ", "JWT"))
                .setClaims(claims)
                .claim("typ", "access")
                .setIssuedAt(Date.from(ZonedDateTime.now().toInstant()))
                .setExpiration(Date.from(ZonedDateTime.now().plusMinutes(minutes).toInstant()))
                .signWith(key)
                .compact();
    }

    public static RefreshTokenBundle generateRefreshToken(Map<String, Object> claims, int min) {
        SecretKey key = Keys.hmacShaKeyFor(JWTUtil.key.getBytes(StandardCharsets.UTF_8));
        String jti = UUID.randomUUID().toString();

        String jwt = Jwts.builder()
                .setHeader(Map.of("typ", "JWT"))
                .setClaims(claims)
                .claim("typ", "refresh")
                .claim("jti", jti)
                .setIssuedAt(Date.from(ZonedDateTime.now().toInstant()))
                .setExpiration(Date.from(ZonedDateTime.now().plusMinutes(min).toInstant()))
                .signWith(key)
                .compact();

        return new RefreshTokenBundle(jwt, jti);
    }

    public record RefreshTokenBundle(String token, String jti) {}

    public static Map<String,Object> validateToken(String token) {
        if(token==null || token.isBlank()) {
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_MISSING, "Token is missing", null);
        }

        Map<String,Object> claim = null;
        try {
            SecretKey key = Keys.hmacShaKeyFor(JWTUtil.key.getBytes(StandardCharsets.UTF_8));
            claim = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claim;

        } catch(ExpiredJwtException e) {
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_EXPIRED, "Token Expired", e);
        } catch(MalformedJwtException e) {
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_MALFORMED, "Token is Malformed", e);
        } catch (UnsupportedJwtException e) {
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_UNSUPPORTED, "Token is unsupported",e);
        } catch (IllegalArgumentException e) {
            throw new JWTAuthenticationException(JwtErrorCode.TOKEN_INVALID, "Token is invalid",e);
        }
    }
}
