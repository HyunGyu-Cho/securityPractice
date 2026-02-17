package com.example.securityPractice.service;

import com.example.securityPractice.dto.MemberDTO;
import com.example.securityPractice.entity.Member;
import com.example.securityPractice.repository.MemberRepository;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
@Builder
public class CustomUserService implements UserDetailsService {
    private final MemberRepository memberRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException{
        Member member = memberRepository.getWithRoles(email);
        if(member == null) {
            throw new UsernameNotFoundException("No Member");
        }

        MemberDTO memberDTO = new MemberDTO(
                member.getEmail(),
                member.getPassword(),
                member.getNickname(),
                member.isSocial(),
                member.getRoleList().stream().map(Enum::name).collect(Collectors.toList())
        );

        log.info(memberDTO);

        return memberDTO;

    }
}
