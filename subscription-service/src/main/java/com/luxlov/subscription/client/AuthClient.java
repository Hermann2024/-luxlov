package com.luxlov.subscription.client;

import com.luxlov.common.model.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth-service", url = "${AUTH_SERVICE_URL:http://localhost:8081}")
public interface AuthClient {
    @GetMapping("/api/auth/profile")
    User getProfile(@RequestHeader("Authorization") String token);
} 