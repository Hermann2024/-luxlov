package com.luxlov.subscription.dto;

import com.luxlov.common.model.Subscription;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class SubscriptionRequest {
    @NotNull(message = "Le type d'abonnement est obligatoire")
    private Subscription.SubscriptionType type;
    @NotNull(message = "Le montant est obligatoire")
    private BigDecimal amount;
    private String paymentMethod; // ex: ORANGE_MONEY, MTN_MONEY
    private String transactionId; // ID de transaction mobile money

    // Getters et Setters
    public Subscription.SubscriptionType getType() { return type; }
    public void setType(Subscription.SubscriptionType type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
} 