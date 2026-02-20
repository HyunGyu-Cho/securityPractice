package com.example.securityPractice.repository;

import com.example.securityPractice.entity.profile.Survey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SurveyRepository extends JpaRepository<Survey, Long> {

    Optional<Survey> findTopByMemberEmailOrderByCreatedAtDesc(String email);
}
