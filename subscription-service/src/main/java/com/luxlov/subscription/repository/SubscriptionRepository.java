package com.luxlov.subscription.repository;

import com.luxlov.common.model.Subscription;
import com.luxlov.common.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByUser(User user);
    Optional<Subscription> findTopByUserOrderByEndDateDesc(User user);
    Optional<Subscription> findByTransactionId(String transactionId);
} 