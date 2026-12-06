package com.luxlov.messaging.repository;

import com.luxlov.messaging.model.ThreadMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ThreadMessageRepository extends JpaRepository<ThreadMessage, Long> {
    List<ThreadMessage> findByMatchIdOrderBySentAtAsc(Long matchId);
    List<ThreadMessage> findByMatchIdAndIdGreaterThanOrderBySentAtAsc(Long matchId, Long id);
    long countByMatchIdAndSenderIdNotAndStatusNot(Long matchId, Long senderId, String status);
}
