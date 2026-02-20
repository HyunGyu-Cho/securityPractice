package com.example.securityPractice.entity.profile;

import com.example.securityPractice.entity.Member;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Survey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_email", nullable = false)
    private Member member;

    @Enumerated(EnumType.STRING)
    private PreferredExerciseType preferredExerciseType;

    @Enumerated(EnumType.STRING)
    private PreferredBodyType preferredBodyType;

    @Enumerated(EnumType.STRING)
    private PreferredDietType preferredDietType;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "survey_workout_days", joinColumns = @JoinColumn(name = "survey_id"))
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Set<WorkoutDay> workoutDays = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "survey_meal_slots", joinColumns = @JoinColumn(name = "survey_id"))
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Set<MealSlot> mealSlots = new LinkedHashSet<>();

    private String note;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
