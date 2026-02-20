package com.example.securityPractice.repository;

import com.example.securityPractice.entity.profile.InbodyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InbodyRecordRepository extends JpaRepository<InbodyRecord, Long> {

    Optional<InbodyRecord> findTopByMemberEmailOrderByMeasuredDateDescCreatedAtDesc(String email);
}
