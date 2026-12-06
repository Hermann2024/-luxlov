package com.luxlov.subscription.controller;

import com.luxlov.subscription.dto.*;
import com.luxlov.subscription.service.StripeBillingService;
import com.luxlov.subscription.service.SubscriptionService;
import com.luxlov.common.model.Subscription;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/subscription")
@CrossOrigin(origins = "*")
public class SubscriptionController {
    @Autowired
    private SubscriptionService subscriptionService;
    @Autowired
    private StripeBillingService stripeBillingService;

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

    @GetMapping("/public/stripe/config")
    public ResponseEntity<Map<String, Object>> stripeConfig() {
        return ResponseEntity.ok(stripeBillingService.publicConfig());
    }

    @PostMapping("/public/stripe/checkout")
    public ResponseEntity<?> stripeCheckout(@RequestBody Map<String, String> body) {
        try {
            String planId = body.getOrDefault("planId", "PREMIUM_MONTHLY");
            String email = body.get("email");
            String userId = body.get("userId");
            return ResponseEntity.ok(stripeBillingService.createCheckout(planId, email, userId));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Erreur Stripe: " + e.getMessage()));
        }
    }

    @PostMapping("/stripe/confirm")
    public ResponseEntity<SubscriptionResponse> confirmStripe(
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, String> body) {
        String sessionId = body.get("sessionId");
        if (sessionId == null || sessionId.isBlank()) {
            sessionId = body.get("session_id");
        }
        SubscriptionResponse response = subscriptionService.confirmStripeCheckout(token, sessionId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/public/stripe/webhook")
    public ResponseEntity<String> stripeWebhook(
            @RequestHeader(value = "Stripe-Signature", required = false) String sig,
            @RequestBody String payload) {
        try {
            var event = stripeBillingService.constructWebhookEvent(payload, sig);
            // Activation principale via /stripe/confirm au retour utilisateur.
            // Webhook = filet de sécurité / logs.
            if ("checkout.session.completed".equals(event.getType())) {
                return ResponseEntity.ok("received:" + event.getType());
            }
            return ResponseEntity.ok("ignored:" + event.getType());
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Webhook invalide: " + e.getMessage());
        }
    }
} 