package com.luxlov.messaging.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "matching-service", url = "${MATCHING_SERVICE_URL:http://localhost:8082}")
public interface MatchingClient {
    @GetMapping("/api/matching/is-matched")
    boolean isMatched(@RequestParam("userId1") Long userId1, @RequestParam("userId2") Long userId2);
}
