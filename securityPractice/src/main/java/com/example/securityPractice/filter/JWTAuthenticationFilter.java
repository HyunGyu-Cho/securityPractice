package com.example.securityPractice.filter;

import com.example.securityPractice.dto.MemberDTO;
import com.example.securityPractice.exception.JWT.JWTAuthenticationException;
import com.example.securityPractice.util.JWTUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RequiredArgsConstructor
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private final JWTUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if(authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            try {
                Claims claims = jwtUtil.validateToken(token);

                String email = claims.get("email", String.class);
                String password = claims.get("password", String.class);
                List<String> roles = (List<String>) claims.get("roleNames");

                MemberDTO dto = new MemberDTO(email, password, "", false, roles);

                //UsernamePasswordAuthenticationToken 은 Authentication 객체의 구현체이다.
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                dto, null, dto.getAuthorities());

                SecurityContextHolder.getContext().setAuthentication(auth);

            } catch (JWTAuthenticationException e) {
                // ✅ JwtErrorCode 기반으로 통일된 응답
                writeJwtError(response, e.getCode().name(), e.getCode().getStatus().value());
                return;

            } catch (Exception e) {
                // ✅ 예상 못한 예외는 TOKEN_INVALID로 처리 (코드 통일)
                writeJwtError(response, "TOKEN_INVALID", HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            /* 이렇게 Exception으로 뭉뚱그리면 에러처리가 깔끔하지 않음.
            catch (Exception e) {
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.getWriter().write("{\"error\":\"INVALID_TOKEN\"}");
                return;
            }*/
        }

        filterChain.doFilter(request, response);
    }

    private void writeJwtError(HttpServletResponse response, String code, int status) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"error\":\"" + code + "\"}");
    }
}
