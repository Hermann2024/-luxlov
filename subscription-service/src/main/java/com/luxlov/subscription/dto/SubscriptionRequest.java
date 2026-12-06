package com.luxlov.subscription.dto;

import com.luxlov.common.model.User;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class SubscriptionRequest {
    @NotNull(message = "Le type d'abonnement est obligatoire")
    private User.SubscriptionType type;
    @NotNull(message = "Le montant est obligatoire")
    private BigDecimal amount;
    private String paymentMethod;
    private String transactionId;
    private String planId;
    private String phoneNumber;

    public User.SubscriptionType getType() { return type; }
    public void setType(User.SubscriptionType type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getPlanId() { return planId; }
    public void setPlanId(String planId) { this.planId = planId; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}
