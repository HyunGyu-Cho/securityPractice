package com.example.securityPractice.service;

import com.example.securityPractice.common.error.BusinessException;
import com.example.securityPractice.common.error.ErrorCode;
import com.example.securityPractice.dto.profile.InbodyRecordRequestDTO;
import com.example.securityPractice.dto.profile.InbodyRecordResponseDTO;
import com.example.securityPractice.dto.profile.SurveyRequestDTO;
import com.example.securityPractice.dto.profile.SurveyResponseDTO;
import com.example.securityPractice.entity.Member;
import com.example.securityPractice.entity.profile.InbodyRecord;
import com.example.securityPractice.entity.profile.Survey;
import com.example.securityPractice.repository.InbodyRecordRepository;
import com.example.securityPractice.repository.MemberRepository;
import com.example.securityPractice.repository.SurveyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final MemberRepository memberRepository;
    private final InbodyRecordRepository inbodyRecordRepository;
    private final SurveyRepository surveyRepository;

    @Transactional
    public InbodyRecordResponseDTO saveInbody(String email, InbodyRecordRequestDTO request) {
        Member member = getMember(email);

        InbodyRecord saved = inbodyRecordRepository.save(
                InbodyRecord.builder()
                        .member(member)
                        .measuredDate(request.measuredDate())
                        .heightCm(request.heightCm())
                        .weightKg(request.weightKg())
                        .skeletalMuscleMassKg(request.skeletalMuscleMassKg())
                        .bodyFatMassKg(request.bodyFatMassKg())
                        .bodyFatPercentage(request.bodyFatPercentage())
                        .bmi(request.bmi())
                        .visceralFatLevel(request.visceralFatLevel())
                        .build()
        );

        return toInbodyResponse(saved);
    }

    @Transactional(readOnly = true)
    public InbodyRecordResponseDTO getLatestInbody(String email) {
        InbodyRecord inbody = inbodyRecordRepository.findTopByMemberEmailOrderByMeasuredDateDescCreatedAtDesc(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.INBODY_NOT_FOUND));
        return toInbodyResponse(inbody);
    }

    @Transactional
    public SurveyResponseDTO saveSurvey(String email, SurveyRequestDTO request) {
        Member member = getMember(email);

        Survey saved = surveyRepository.save(
                Survey.builder()
                        .member(member)
                        .preferredExerciseType(request.preferredExerciseType())
                        .preferredBodyType(request.preferredBodyType())
                        .preferredDietType(request.preferredDietType())
                        .workoutDays(new LinkedHashSet<>(request.workoutDays()))
                        .mealSlots(new LinkedHashSet<>(request.mealSlots()))
                        .note(request.note())
                        .build()
        );

        return toSurveyResponse(saved);
    }

    @Transactional(readOnly = true)
    public SurveyResponseDTO getLatestSurvey(String email) {
        Survey survey = surveyRepository.findTopByMemberEmailOrderByCreatedAtDesc(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.SURVEY_NOT_FOUND));
        return toSurveyResponse(survey);
    }

    private Member getMember(String email) {
        return memberRepository.findById(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
    }

    private InbodyRecordResponseDTO toInbodyResponse(InbodyRecord inbody) {
        return new InbodyRecordResponseDTO(
                inbody.getId(),
                inbody.getMeasuredDate(),
                inbody.getHeightCm(),
                inbody.getWeightKg(),
                inbody.getSkeletalMuscleMassKg(),
                inbody.getBodyFatMassKg(),
                inbody.getBodyFatPercentage(),
                inbody.getBmi(),
                inbody.getVisceralFatLevel(),
                inbody.getCreatedAt()
        );
    }

    private SurveyResponseDTO toSurveyResponse(Survey survey) {
        return new SurveyResponseDTO(
                survey.getId(),
                survey.getPreferredExerciseType(),
                survey.getPreferredBodyType(),
                survey.getPreferredDietType(),
                survey.getWorkoutDays(),
                survey.getMealSlots(),
                survey.getNote(),
                survey.getCreatedAt()
        );
    }
}
