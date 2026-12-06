package com.luxlov.messaging.repository;

import com.luxlov.messaging.model.MatchSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MatchSessionRepository extends JpaRepository<MatchSession, Long> {
    List<MatchSession> findByHumanUserIdOrderByMatchedAtDesc(Long humanUserId);
    Optional<MatchSession> findByHumanUserIdAndProfileId(Long humanUserId, Long profileId);
    boolean existsByMatchIdAndHumanUserId(Long matchId, Long humanUserId);
}
