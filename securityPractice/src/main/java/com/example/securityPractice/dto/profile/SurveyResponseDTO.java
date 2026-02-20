package com.example.securityPractice.dto.profile;

import com.example.securityPractice.entity.profile.MealSlot;
import com.example.securityPractice.entity.profile.PreferredBodyType;
import com.example.securityPractice.entity.profile.PreferredDietType;
import com.example.securityPractice.entity.profile.PreferredExerciseType;
import com.example.securityPractice.entity.profile.WorkoutDay;

import java.time.LocalDateTime;
import java.util.Set;

public record SurveyResponseDTO(
        Long id,
        PreferredExerciseType preferredExerciseType,
        PreferredBodyType preferredBodyType,
        PreferredDietType preferredDietType,
        Set<WorkoutDay> workoutDays,
        Set<MealSlot> mealSlots,
        String note,
        LocalDateTime createdAt
) {
}
