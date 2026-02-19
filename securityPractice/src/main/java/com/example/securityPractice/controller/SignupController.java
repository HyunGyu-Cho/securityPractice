package com.example.securityPractice.controller;

import com.example.securityPractice.dto.SignupRequestDTO;
import jakarta.validation.Valid;
import com.example.securityPractice.service.SignupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class SignupController {
    private final SignupService service;

    @PostMapping("/api/auth/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequestDTO dto) {
        service.signup(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("ok", true));
    }
}
