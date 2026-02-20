package com.example.securityPractice.dto.profile;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record InbodyRecordResponseDTO(
        Long id,
        LocalDate measuredDate,
        Double heightCm,
        Double weightKg,
        Double skeletalMuscleMassKg,
        Double bodyFatMassKg,
        Double bodyFatPercentage,
        Double bmi,
        Integer visceralFatLevel,
        LocalDateTime createdAt
) {
}
