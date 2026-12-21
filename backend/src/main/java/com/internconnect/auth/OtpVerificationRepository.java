package com.internconnect.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.Optional;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
    Optional<OtpVerification> findTopByTargetAndPurposeOrderByCreatedAtDesc(String target, String purpose);
    Optional<OtpVerification> findByChallengeId(String challengeId);
    long countByTargetAndPurposeAndCreatedAtAfter(String target, String purpose, Instant after);
}
