package com.example.securityPractice.dto.profile;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record InbodyRecordRequestDTO(
        @NotNull @PastOrPresent LocalDate measuredDate,
        @NotNull @Positive Double heightCm,
        @NotNull @Positive Double weightKg,
        @NotNull @Positive Double skeletalMuscleMassKg,
        @NotNull @Positive Double bodyFatMassKg,
        @NotNull @Positive Double bodyFatPercentage,
        @NotNull @Positive Double bmi,
        @NotNull @Positive Integer visceralFatLevel
) {
}
