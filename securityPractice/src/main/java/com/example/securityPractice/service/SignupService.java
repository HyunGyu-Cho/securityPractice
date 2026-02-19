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
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
public class SignupService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void signup(SignupRequestDTO dto) {
        //이메일 중복검사
        if(memberRepository.existsById(dto.getEmail())) {
            throw new IllegalStateException("Email is already exists");
        }

        //비밀번호 인코딩
        String encodedPw = passwordEncoder.encode(dto.getPassword());
        
        //Member Entity 만들고 DB에 저장
        Member member = Member.builder()
                .email(dto.getEmail())
                .password(encodedPw)
                .nickname(dto.getNickname())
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
