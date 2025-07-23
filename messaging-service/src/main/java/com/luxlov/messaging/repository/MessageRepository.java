package com.luxlov.messaging.repository;

import com.luxlov.common.model.Message;
import com.luxlov.common.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByMatchOrderBySentAtAsc(Match match);
    List<Message> findByMatchAndIdGreaterThanOrderBySentAtAsc(Match match, Long lastMessageId);
} 