package com.luxlov.messaging.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "matching-service")
public interface MatchingClient {
    @GetMapping("/api/matching/is-matched")
    boolean isMatched(@RequestParam Long userId1, @RequestParam Long userId2);
} 