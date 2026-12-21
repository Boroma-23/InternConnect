package com.internconnect.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {
    Optional<Session> findByRefreshTokenHash(String hash);
    List<Session> findByUserIdOrderByCreatedAtDesc(Long userId);
}
