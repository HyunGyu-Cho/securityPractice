package com.example.securityPractice.filter;

import com.example.securityPractice.common.dto.ApiResponse;
import com.example.securityPractice.common.error.BusinessException;
import com.example.securityPractice.common.error.ErrorCode;
import com.example.securityPractice.dto.MemberDTO;
import com.example.securityPractice.util.JWTUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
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

    @SuppressWarnings("unchecked")
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            String token = authHeader.substring(7);

            try {
                Claims claims = jwtUtil.validateAccessToken(token);

                String email = claims.get("email", String.class);
                List<String> roles = (List<String>) claims.get("roleNames");

                MemberDTO dto = new MemberDTO(email, "", "", false, roles);

                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        dto, null, dto.getAuthorities());

                SecurityContextHolder.getContext().setAuthentication(auth);

            } catch (BusinessException e) {
                ErrorCode code = e.getErrorCode();
                writeJwtError(response, code.getCode(), code.getStatus().value());
                return;

            } catch (Exception e) {
                writeJwtError(response, "TOKEN_INVALID", HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void writeJwtError(HttpServletResponse response, String code, int status) throws IOException {
        ApiResponse<Void> body = ApiResponse.error(code, "Token authentication failed.");
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(String.format(
                "{\"success\":false,\"code\":\"%s\",\"message\":\"%s\"}",
                body.code(), body.message()
        ));
    }
}
