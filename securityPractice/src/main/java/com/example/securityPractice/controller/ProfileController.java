package com.example.securityPractice.controller;

import com.example.securityPractice.dto.MemberDTO;
import com.example.securityPractice.dto.profile.InbodyRecordRequestDTO;
import com.example.securityPractice.dto.profile.InbodyRecordResponseDTO;
import com.example.securityPractice.dto.profile.SurveyRequestDTO;
import com.example.securityPractice.dto.profile.SurveyResponseDTO;
import com.example.securityPractice.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/inbody")
    public InbodyRecordResponseDTO saveInbody(
            @AuthenticationPrincipal MemberDTO member,
            @Valid @RequestBody InbodyRecordRequestDTO request
    ) {
        return profileService.saveInbody(member.getEmail(), request);
    }

    @GetMapping("/inbody/latest")
    public InbodyRecordResponseDTO getLatestInbody(@AuthenticationPrincipal MemberDTO member) {
        return profileService.getLatestInbody(member.getEmail());
    }

    @PostMapping("/survey")
    public SurveyResponseDTO saveSurvey(
            @AuthenticationPrincipal MemberDTO member,
            @Valid @RequestBody SurveyRequestDTO request
    ) {
        return profileService.saveSurvey(member.getEmail(), request);
    }

    @GetMapping("/survey/latest")
    public SurveyResponseDTO getLatestSurvey(@AuthenticationPrincipal MemberDTO member) {
        return profileService.getLatestSurvey(member.getEmail());
    }
}
