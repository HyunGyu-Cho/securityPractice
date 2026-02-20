package com.example.securityPractice.dto.profile;

import com.example.securityPractice.entity.profile.MealSlot;
import com.example.securityPractice.entity.profile.PreferredBodyType;
import com.example.securityPractice.entity.profile.PreferredDietType;
import com.example.securityPractice.entity.profile.PreferredExerciseType;
import com.example.securityPractice.entity.profile.WorkoutDay;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record SurveyRequestDTO(
        @NotNull PreferredExerciseType preferredExerciseType,
        @NotNull PreferredBodyType preferredBodyType,
        @NotNull PreferredDietType preferredDietType,
        @NotEmpty Set<WorkoutDay> workoutDays,
        @NotEmpty Set<MealSlot> mealSlots,
        @Size(max = 1000) String note
) {
}
