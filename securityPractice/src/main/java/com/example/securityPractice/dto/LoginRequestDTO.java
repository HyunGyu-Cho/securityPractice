package com.example.securityPractice.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.log4j.Log4j2;

@Getter
@Setter
@Log4j2
public class LoginRequestDTO {
    private String email;
    private String password;
}
