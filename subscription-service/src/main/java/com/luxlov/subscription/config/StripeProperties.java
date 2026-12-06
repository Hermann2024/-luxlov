package com.luxlov.subscription.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "stripe")
public class StripeProperties {
    private String secretKey = "";
    private String publishableKey = "";
    private String webhookSecret = "";
    private String priceMonthly = "";
    private String priceQuarterly = "";
    private String priceYearly = "";
    private String successUrl = "http://localhost/subscription?checkout=success";
    private String cancelUrl = "http://localhost/subscription?checkout=cancel";

    public String getSecretKey() { return secretKey; }
    public void setSecretKey(String secretKey) { this.secretKey = secretKey; }
    public String getPublishableKey() { return publishableKey; }
    public void setPublishableKey(String publishableKey) { this.publishableKey = publishableKey; }
    public String getWebhookSecret() { return webhookSecret; }
    public void setWebhookSecret(String webhookSecret) { this.webhookSecret = webhookSecret; }
    public String getPriceMonthly() { return priceMonthly; }
    public void setPriceMonthly(String priceMonthly) { this.priceMonthly = priceMonthly; }
    public String getPriceQuarterly() { return priceQuarterly; }
    public void setPriceQuarterly(String priceQuarterly) { this.priceQuarterly = priceQuarterly; }
    public String getPriceYearly() { return priceYearly; }
    public void setPriceYearly(String priceYearly) { this.priceYearly = priceYearly; }
    public String getSuccessUrl() { return successUrl; }
    public void setSuccessUrl(String successUrl) { this.successUrl = successUrl; }
    public String getCancelUrl() { return cancelUrl; }
    public void setCancelUrl(String cancelUrl) { this.cancelUrl = cancelUrl; }

    public boolean isConfigured() {
        return secretKey != null && !secretKey.isBlank() && !secretKey.contains("...");
    }

    public String priceIdForPlan(String planId) {
        if (planId == null) return null;
        return switch (planId) {
            case "PREMIUM_MONTHLY" -> priceMonthly;
            case "PREMIUM_QUARTERLY" -> priceQuarterly;
            case "PREMIUM_YEARLY" -> priceYearly;
            default -> null;
        };
    }
}
