package com.example.securityPractice.service;

import com.example.securityPractice.dto.SignupRequestDTO;
import com.example.securityPractice.entity.Member;
import com.example.securityPractice.entity.role.Role;
import com.example.securityPractice.exception.Signup.SignupErrorCode;
import com.example.securityPractice.exception.Signup.SignupException;
import com.example.securityPractice.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Log4j2
@RequiredArgsConstructor
public class SignupService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void signup(SignupRequestDTO dto) {
        String email = dto.getEmail().trim().toLowerCase();

        if (memberRepository.existsById(email)) {
            throw new SignupException(SignupErrorCode.EMAIL_ALREADY_EXISTS);
        }

        String encodedPassword = passwordEncoder.encode(dto.getPassword());

        Member member = Member.builder()
                .email(email)
                .password(encodedPassword)
                .nickname(dto.getNickname().trim())
                .social(false)
                .build();
        member.addRole(Role.USER);

        try {
            memberRepository.save(member);
        } catch (DataIntegrityViolationException e) {
            throw new SignupException(SignupErrorCode.EMAIL_ALREADY_EXISTS, e);
        }
    }
}
