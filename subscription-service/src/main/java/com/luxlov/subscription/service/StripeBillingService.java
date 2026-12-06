package com.luxlov.subscription.service;

import com.luxlov.subscription.config.StripeProperties;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class StripeBillingService {

    private final StripeProperties props;

    public StripeBillingService(StripeProperties props) {
        this.props = props;
        if (props.isConfigured()) {
            Stripe.apiKey = props.getSecretKey();
        }
    }

    public Map<String, Object> publicConfig() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put("enabled", props.isConfigured());
        cfg.put("publishableKey", props.getPublishableKey() == null ? "" : props.getPublishableKey());
        cfg.put("plans", Map.of(
                "PREMIUM_MONTHLY", Map.of("name", "Élan", "amount", 2400, "currency", "eur", "interval", "month"),
                "PREMIUM_QUARTERLY", Map.of("name", "Passion", "amount", 5800, "currency", "eur", "interval", "month", "intervalCount", 3),
                "PREMIUM_YEARLY", Map.of("name", "Absolu", "amount", 14900, "currency", "eur", "interval", "year")
        ));
        return cfg;
    }

    public Map<String, String> createCheckout(String planId, String customerEmail, String userId) throws StripeException {
        if (!props.isConfigured()) {
            throw new IllegalStateException("Stripe n'est pas configuré (STRIPE_SECRET_KEY manquant)");
        }
        String priceId = props.priceIdForPlan(planId);
        if (priceId == null || priceId.isBlank() || priceId.contains("...")) {
            throw new IllegalArgumentException("Price ID Stripe manquant pour le plan " + planId);
        }

        SessionCreateParams.Builder builder = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                .setSuccessUrl(props.getSuccessUrl() + "&session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(props.getCancelUrl())
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setPrice(priceId)
                        .setQuantity(1L)
                        .build())
                .putMetadata("planId", planId)
                .putMetadata("brand", "Veloura")
                .setSubscriptionData(SessionCreateParams.SubscriptionData.builder()
                        .putMetadata("planId", planId)
                        .putMetadata("brand", "Veloura")
                        .putMetadata("userId", userId == null ? "" : userId)
                        .build());

        if (userId != null && !userId.isBlank()) {
            builder.setClientReferenceId(userId);
            builder.putMetadata("userId", userId);
        }

        if (customerEmail != null && !customerEmail.isBlank()) {
            builder.setCustomerEmail(customerEmail);
        }

        Session session = Session.create(builder.build());
        Map<String, String> out = new HashMap<>();
        out.put("sessionId", session.getId());
        out.put("url", session.getUrl());
        return out;
    }

    /** Vérifie qu'une session Checkout est payée / complète. */
    public Session retrievePaidSession(String sessionId) throws StripeException {
        if (!props.isConfigured()) {
            throw new IllegalStateException("Stripe n'est pas configuré");
        }
        Session session = Session.retrieve(sessionId);
        String status = session.getStatus();
        String paymentStatus = session.getPaymentStatus();
        boolean ok = "complete".equalsIgnoreCase(status)
                && ("paid".equalsIgnoreCase(paymentStatus) || "no_payment_required".equalsIgnoreCase(paymentStatus));
        if (!ok) {
            throw new IllegalStateException("Paiement non confirmé (status=" + status + ", payment=" + paymentStatus + ")");
        }
        return session;
    }

    public Event constructWebhookEvent(String payload, String sigHeader) throws Exception {
        if (props.getWebhookSecret() == null || props.getWebhookSecret().isBlank()
                || props.getWebhookSecret().contains("...")) {
            throw new IllegalStateException("STRIPE_WEBHOOK_SECRET manquant");
        }
        return Webhook.constructEvent(payload, sigHeader, props.getWebhookSecret());
    }

    public static String planIdFromSession(Session session) {
        if (session.getMetadata() != null && session.getMetadata().get("planId") != null) {
            return session.getMetadata().get("planId");
        }
        return "PREMIUM_MONTHLY";
    }

    public static int monthsForPlan(String planId) {
        if (planId == null) return 1;
        return switch (planId) {
            case "PREMIUM_QUARTERLY" -> 3;
            case "PREMIUM_YEARLY" -> 12;
            default -> 1;
        };
    }

    public static long amountCentsForPlan(String planId) {
        if (planId == null) return 2400L;
        return switch (planId) {
            case "PREMIUM_QUARTERLY" -> 5800L;
            case "PREMIUM_YEARLY" -> 14900L;
            default -> 2400L;
        };
    }
}
