package com.luxlov.subscription.controller;

import com.luxlov.subscription.dto.*;
import com.luxlov.subscription.service.SubscriptionService;
import com.luxlov.common.model.Subscription;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscription")
@CrossOrigin(origins = "*")
public class SubscriptionController {
    @Autowired
    private SubscriptionService subscriptionService;

    @PostMapping("/subscribe")
    public ResponseEntity<SubscriptionResponse> subscribe(@RequestHeader("Authorization") String token,
                                                         @Valid @RequestBody SubscriptionRequest request) {
        SubscriptionResponse response = subscriptionService.subscribe(token, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<SubscriptionStatusResponse> getStatus(@RequestHeader("Authorization") String token) {
        SubscriptionStatusResponse response = subscriptionService.getStatus(token);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/renew")
    public ResponseEntity<SubscriptionResponse> renew(@RequestHeader("Authorization") String token) {
        SubscriptionResponse response = subscriptionService.renew(token);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<Subscription>> getHistory(@RequestHeader("Authorization") String token) {
        List<Subscription> history = subscriptionService.getHistory(token);
        return ResponseEntity.ok(history);
    }
} 