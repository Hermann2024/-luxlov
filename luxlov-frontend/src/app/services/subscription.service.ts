import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { environment } from '../../environments/environment';

export interface Subscription {
  id: number;
  userId: number;
  type: 'FREE' | 'PREMIUM' | 'VIP';
  status: 'ACTIVE' | 'EXPIRED' | 'CANCELLED' | 'PENDING';
  amount: number;
  currency: string;
  startDate: string;
  endDate: string;
  paymentMethod: string;
  transactionId: string;
  createdAt: string;
}

export interface SubscriptionRequest {
  type?: 'PREMIUM' | 'VIP';
  planId?: string;
  amount?: number;
  paymentMethod: string;
  phoneNumber?: string;
  transactionId?: string;
}

export interface SubscriptionResponse {
  success: boolean;
  message: string;
  subscription?: Subscription;
}

export interface SubscriptionStatusResponse {
  active: boolean;
  message: string;
  type: 'FREE' | 'PREMIUM' | 'VIP';
  expiryDate: string;
}

export interface PaymentMethod {
  id: string;
  name: string;
  icon: string;
  description: string;
}

@Injectable({
  providedIn: 'root'
})
export class SubscriptionService {
  private apiUrl = environment.subscriptionServiceUrl;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) { }

  subscribe(subscriptionRequest: SubscriptionRequest): Observable<SubscriptionResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<SubscriptionResponse>(`${this.apiUrl}/subscribe`, subscriptionRequest, { headers });
  }

  getStatus(): Observable<SubscriptionStatusResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<SubscriptionStatusResponse>(`${this.apiUrl}/status`, { headers });
  }

  getSubscriptionStatus(): Observable<any> {
    return this.getStatus();
  }

  renew(): Observable<SubscriptionResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<SubscriptionResponse>(`${this.apiUrl}/renew`, {}, { headers });
  }

  getHistory(): Observable<Subscription[]> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<Subscription[]>(`${this.apiUrl}/history`, { headers });
  }

  getSubscriptionHistory(): Observable<any[]> {
    return this.getHistory() as Observable<any[]>;
  }

  getStripeConfig(): Observable<{ enabled: boolean; publishableKey: string }> {
    return this.http.get<{ enabled: boolean; publishableKey: string }>(
      `${this.apiUrl}/public/stripe/config`
    );
  }

  createStripeCheckout(planId: string, email?: string, userId?: number | string): Observable<{ url: string; sessionId: string }> {
    return this.http.post<{ url: string; sessionId: string }>(
      `${this.apiUrl}/public/stripe/checkout`,
      { planId, email, userId: userId != null ? String(userId) : undefined }
    );
  }

  confirmStripeCheckout(sessionId: string): Observable<SubscriptionResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<SubscriptionResponse>(
      `${this.apiUrl}/stripe/confirm`,
      { sessionId },
      { headers }
    );
  }

  cancelSubscription(): Observable<SubscriptionResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<SubscriptionResponse>(`${this.apiUrl}/cancel`, {}, { headers });
  }

  // Méthodes utilitaires
  getAvailablePaymentMethods(): PaymentMethod[] {
    return [
      {
        id: 'orange_money',
        name: 'Orange Money',
        icon: 'assets/icons/orange-money.png',
        description: 'Paiement via Orange Money'
      },
      {
        id: 'mtn_money',
        name: 'MTN Mobile Money',
        icon: 'assets/icons/mtn-money.png',
        description: 'Paiement via MTN Mobile Money'
      },
      {
        id: 'moov_money',
        name: 'Moov Money',
        icon: 'assets/icons/moov-money.png',
        description: 'Paiement via Moov Money'
      },
      {
        id: 'airtel_money',
        name: 'Airtel Money',
        icon: 'assets/icons/airtel-money.png',
        description: 'Paiement via Airtel Money'
      }
    ];
  }

  getSubscriptionPlans() {
    return [
      {
        type: 'PREMIUM',
        name: 'Premium',
        price: 10000,
        currency: 'XOF',
        duration: '1 mois',
        features: [
          'Swipe illimité',
          'Super likes illimités',
          'Voir qui vous a liké',
          'Annuler le dernier swipe',
          'Accès au chat'
        ]
      },
      {
        type: 'VIP',
        name: 'VIP',
        price: 25000,
        currency: 'XOF',
        duration: '3 mois',
        features: [
          'Toutes les fonctionnalités Premium',
          'Priorité dans les suggestions',
          'Statistiques détaillées',
          'Support prioritaire',
          'Filtres avancés'
        ]
      }
    ];
  }

  formatPrice(amount: number, currency: string): string {
    return new Intl.NumberFormat('fr-FR', {
      style: 'currency',
      currency: currency
    }).format(amount);
  }

  isSubscriptionActive(status: string): boolean {
    return status === 'ACTIVE';
  }

  getDaysUntilExpiry(endDate: string): number {
    const end = new Date(endDate);
    const now = new Date();
    const diffTime = end.getTime() - now.getTime();
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return Math.max(0, diffDays);
  }

  canUseFeature(feature: string): boolean {
    const currentUser = this.authService.currentUserValue;
    if (!currentUser) return false;

    switch (feature) {
      case 'unlimited_swipes':
      case 'super_likes':
      case 'see_likes':
      case 'undo_swipe':
      case 'chat':
        return currentUser.subscriptionType !== 'FREE';
      case 'priority_suggestions':
      case 'advanced_filters':
        return currentUser.subscriptionType === 'VIP';
      default:
        return true;
    }
  }
} 