package com.internconnect.auth;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
    Optional<OtpVerification> findTopByTargetAndPurposeOrderByCreatedAtDesc(String target, String purpose);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from OtpVerification o where o.challengeId = :challengeId")
    Optional<OtpVerification> findLockedByChallengeId(@Param("challengeId") String challengeId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from OtpVerification o where o.target = :target and o.purpose = :purpose order by o.createdAt desc limit 1")
    Optional<OtpVerification> findLatestLocked(@Param("target") String target, @Param("purpose") String purpose);

    long countByTargetAndPurposeAndCreatedAtAfter(String target, String purpose, Instant after);
}
