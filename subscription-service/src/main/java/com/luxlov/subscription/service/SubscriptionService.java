package com.luxlov.subscription.service;

import com.luxlov.common.model.Subscription;
import com.luxlov.common.model.User;
import com.luxlov.subscription.dto.*;
import com.luxlov.subscription.repository.SubscriptionRepository;
import com.luxlov.subscription.client.AuthClient;
import com.stripe.model.checkout.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SubscriptionService {
    @Autowired
    private SubscriptionRepository subscriptionRepository;
    @Autowired
    private AuthClient authClient;
    @Autowired
    private StripeBillingService stripeBillingService;

    public SubscriptionResponse subscribe(String token, SubscriptionRequest request) {
        User user = getUserFromToken(token);
        if (user == null) {
            return new SubscriptionResponse(false, "Utilisateur non trouvé", null);
        }
        // Vérifier si déjà abonné
        Optional<Subscription> lastSubOpt = subscriptionRepository.findTopByUserOrderByEndDateDesc(user);
        if (lastSubOpt.isPresent() && lastSubOpt.get().getEndDate().isAfter(LocalDateTime.now())) {
            return new SubscriptionResponse(false, "Vous avez déjà un abonnement actif", lastSubOpt.get());
        }
        // Simuler la validation du paiement mobile money (mock)
        if (!mockValidateMobileMoney(request.getTransactionId())) {
            return new SubscriptionResponse(false, "Paiement non validé", null);
        }
        // Créer l'abonnement
        Subscription sub = new Subscription();
        sub.setUser(user);
        sub.setType(request.getType());
        sub.setAmount(request.getAmount());
        sub.setCurrency("XOF");
        sub.setPaymentMethod(request.getPaymentMethod());
        sub.setTransactionId(request.getTransactionId());
        sub.setStatus(Subscription.SubscriptionStatus.ACTIVE);
        sub.setStartDate(LocalDateTime.now());
        sub.setEndDate(LocalDateTime.now().plusMonths(1));
        Subscription saved = subscriptionRepository.save(sub);
        return new SubscriptionResponse(true, "Abonnement activé avec succès", saved);
    }

    public SubscriptionStatusResponse getStatus(String token) {
        User user = getUserFromToken(token);
        if (user == null) {
            return new SubscriptionStatusResponse(false, "Utilisateur non trouvé", null, null);
        }
        Optional<Subscription> lastSubOpt = subscriptionRepository.findTopByUserOrderByEndDateDesc(user);
        if (lastSubOpt.isPresent() && lastSubOpt.get().getEndDate().isAfter(LocalDateTime.now())) {
            Subscription sub = lastSubOpt.get();
            return new SubscriptionStatusResponse(true, "Abonnement actif", sub.getType(), sub.getEndDate().format(DateTimeFormatter.ISO_DATE_TIME));
        }
        return new SubscriptionStatusResponse(false, "Aucun abonnement actif", null, null);
    }

    public SubscriptionResponse renew(String token) {
        User user = getUserFromToken(token);
        if (user == null) {
            return new SubscriptionResponse(false, "Utilisateur non trouvé", null);
        }
        Optional<Subscription> lastSubOpt = subscriptionRepository.findTopByUserOrderByEndDateDesc(user);
        if (lastSubOpt.isEmpty() || lastSubOpt.get().getEndDate().isBefore(LocalDateTime.now())) {
            return new SubscriptionResponse(false, "Aucun abonnement à renouveler", null);
        }
        Subscription last = lastSubOpt.get();
        last.setEndDate(last.getEndDate().plusMonths(1));
        Subscription saved = subscriptionRepository.save(last);
        return new SubscriptionResponse(true, "Abonnement renouvelé", saved);
    }

    public List<Subscription> getHistory(String token) {
        User user = getUserFromToken(token);
        if (user == null) return List.of();
        return subscriptionRepository.findByUser(user);
    }

    /** Active l’abonnement après retour Stripe Checkout (session payée). */
    public SubscriptionResponse confirmStripeCheckout(String token, String sessionId) {
        User user = getUserFromToken(token);
        if (user == null) {
            return new SubscriptionResponse(false, "Utilisateur non trouvé", null);
        }
        if (sessionId == null || sessionId.isBlank()) {
            return new SubscriptionResponse(false, "session_id manquant", null);
        }

        Optional<Subscription> existingTx = subscriptionRepository.findByTransactionId(sessionId);
        if (existingTx.isPresent()) {
            return new SubscriptionResponse(true, "Abonnement déjà activé", existingTx.get());
        }

        try {
            Session session = stripeBillingService.retrievePaidSession(sessionId);
            String planId = StripeBillingService.planIdFromSession(session);
            String ref = session.getClientReferenceId();
            if (ref != null && !ref.isBlank() && user.getId() != null
                    && !ref.equals(String.valueOf(user.getId()))) {
                return new SubscriptionResponse(false, "Session Stripe non associée à ce compte", null);
            }

            Optional<Subscription> lastSubOpt = subscriptionRepository.findTopByUserOrderByEndDateDesc(user);
            if (lastSubOpt.isPresent() && lastSubOpt.get().getEndDate().isAfter(LocalDateTime.now())
                    && lastSubOpt.get().getStatus() == Subscription.SubscriptionStatus.ACTIVE) {
                Subscription last = lastSubOpt.get();
                last.setEndDate(last.getEndDate().plusMonths(StripeBillingService.monthsForPlan(planId)));
                last.setTransactionId(sessionId);
                last.setPaymentMethod("STRIPE");
                Subscription saved = subscriptionRepository.save(last);
                return new SubscriptionResponse(true, "Abonnement prolongé via Stripe", saved);
            }

            Subscription sub = new Subscription();
            sub.setUser(user);
            sub.setType(User.SubscriptionType.PREMIUM);
            sub.setAmount(BigDecimal.valueOf(StripeBillingService.amountCentsForPlan(planId))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            sub.setCurrency("EUR");
            sub.setPaymentMethod("STRIPE");
            sub.setTransactionId(sessionId);
            sub.setStatus(Subscription.SubscriptionStatus.ACTIVE);
            sub.setStartDate(LocalDateTime.now());
            sub.setEndDate(LocalDateTime.now().plusMonths(StripeBillingService.monthsForPlan(planId)));
            Subscription saved = subscriptionRepository.save(sub);
            return new SubscriptionResponse(true, "Abonnement Stripe activé", saved);
        } catch (IllegalStateException e) {
            return new SubscriptionResponse(false, e.getMessage(), null);
        } catch (Exception e) {
            return new SubscriptionResponse(false, "Erreur confirmation Stripe: " + e.getMessage(), null);
        }
    }

    // --- MOCKS ---
    private User getUserFromToken(String token) {
        try {
            return authClient.getProfile(token);
        } catch (Exception e) {
            return null;
        }
    }
    private boolean mockValidateMobileMoney(String transactionId) {
        // Simule la validation d'un paiement mobile money
        return transactionId != null && !transactionId.isEmpty();
    }
} 