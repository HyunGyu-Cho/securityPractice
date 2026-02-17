package com.example.securityPractice.filter;

import com.example.securityPractice.dto.MemberDTO;
import com.example.securityPractice.util.JWTAuthenticationException;
import com.example.securityPractice.util.JWTUtil;
import com.example.securityPractice.util.JwtErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Log4j2
//@RequiredArgsConstructor
public class JWTAuthenticationFilter extends OncePerRequestFilter {
    //private final JWTUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        log.info("-----------------JWTCheckFilterStart");

       try {
           String authHeader = request.getHeader("Authentication");
           if (authHeader == null || !authHeader.startsWith("Bearer ")) {
               filterChain.doFilter(request, response);
               return;
           }

           String accessToken = authHeader.substring(7);
           Map<String, Object> claims = JWTUtil.validateToken(accessToken);
           log.info("JWT claims: " + claims);
           //Todo: 여기서 Claims를 Authentication으로 만들어 SecurityContext 세팅
           String email = (String) claims.get("email");
           String password = (String) claims.get("password");
           String nickname = (String) claims.get("nickname");
           boolean social = (boolean) claims.get("social");
           List<String> roleNames = (List<String>) claims.get("roleNames");

           MemberDTO memberDTO = new MemberDTO(email, password, nickname, social, roleNames);
           log.info("----------memberDTO----------");
           log.info(memberDTO);
           log.info(memberDTO.getAuthorities());
           log.info("----------memberDTO exit----------");

           UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken
                   (memberDTO, password, memberDTO.getAuthorities());

           SecurityContextHolder.getContext().setAuthentication(authenticationToken);

           filterChain.doFilter(request, response);
       } catch(JWTAuthenticationException e) {
           JwtErrorCode code = e.getCode();

           if(code==JwtErrorCode.TOKEN_EXPIRED) {
               log.info("JWT Expired: {}", e.getMessage());
           } else {
               log.warn("JWT Auth failed: code={}, msg={}", code.name(), e.getMessage(), e);
           }

           response.setStatus(code.getStatus().value());
           response.setContentType("application/json; charset=UTF-8");

           ObjectMapper om = new ObjectMapper();
           om.writeValue(response.getWriter(), Map.of("code", code.name(), "message","Unauthorized"));

           return;
       }

    }
}
