package com.example.securityPractice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Log4j2
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SignupRequestDTO {
    private String email;
    private String password;
    private String nickname;
}
