package com.example.securityPractice.entity.profile;

import com.example.securityPractice.entity.Member;
import jakarta.persistence.Entity;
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

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InbodyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_email", nullable = false)
    private Member member;

    private LocalDate measuredDate;

    private Double heightCm;
    private Double weightKg;
    private Double skeletalMuscleMassKg;
    private Double bodyFatMassKg;
    private Double bodyFatPercentage;
    private Double bmi;
    private Integer visceralFatLevel;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
