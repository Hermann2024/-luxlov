import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { ActivatedRoute, Router } from '@angular/router';
import { SubscriptionService } from '../../services/subscription.service';
import { AuthService } from '../../services/auth.service';
import { User } from '../../../common/model/User';
import { Subscription } from '../../../common/model/Subscription';

@Component({
  selector: 'app-subscription',
  templateUrl: './subscription.component.html',
  styleUrls: ['./subscription.component.css']
})
export class SubscriptionComponent implements OnInit {
  subscriptionForm: FormGroup;
  currentUser: User | null = null;
  currentSubscription: Subscription | null = null;
  subscriptionHistory: Subscription[] = [];
  loading = false;
  historyLoading = false;
  processingPayment = false;
  stripeEnabled = false;
  stripeCheckoutLoading = false;

  // Payment methods
  paymentMethods = [
    { value: 'MOOV_MONEY', label: 'Moov Money', icon: 'phone_android' },
    { value: 'MTN_MOBILE_MONEY', label: 'MTN Mobile Money', icon: 'phone_android' },
    { value: 'ORANGE_MONEY', label: 'Orange Money', icon: 'phone_android' },
    { value: 'WAVE', label: 'Wave', icon: 'account_balance_wallet' },
    { value: 'CARD', label: 'Carte bancaire', icon: 'credit_card' }
  ];

  // Subscription plans — gratuit pour les femmes côté produit
  isWoman = false;

  subscriptionPlans = [
    {
      id: 'PREMIUM_MONTHLY',
      name: 'Élan',
      price: 24,
      currency: 'EUR',
      duration: '1 mois',
      stripePriceEnv: 'monthly',
      features: [
        'Profils & messages illimités',
        'Mode incognito (vu sans être vu)',
        'Facturation discrète',
        'Annuler le dernier swipe'
      ],
      popular: false
    },
    {
      id: 'PREMIUM_QUARTERLY',
      name: 'Passion',
      price: 58,
      currency: 'EUR',
      duration: '3 mois',
      stripePriceEnv: 'quarterly',
      features: [
        'Tout Élan inclus',
        '~19 € / mois',
        'Boost discret',
        'Support prioritaire'
      ],
      popular: true
    },
    {
      id: 'PREMIUM_YEARLY',
      name: 'Absolu',
      price: 149,
      currency: 'EUR',
      duration: '12 mois',
      stripePriceEnv: 'yearly',
      features: [
        'Tout Passion inclus',
        '~12 € / mois',
        'Badge Elite',
        'Accès anticipé'
      ],
      popular: false
    }
  ];

  constructor(
    private formBuilder: FormBuilder,
    private subscriptionService: SubscriptionService,
    private authService: AuthService,
    private snackBar: MatSnackBar,
    private dialog: MatDialog,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.subscriptionForm = this.formBuilder.group({
      planId: ['', Validators.required],
      paymentMethod: ['', Validators.required],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^(\+225|225)?[0-9]{10}$/)]],
      acceptTerms: [false, Validators.requiredTrue]
    });
  }

  ngOnInit(): void {
    this.currentUser = this.authService.getCurrentUser();
    this.isWoman = this.currentUser?.gender === 'FEMALE';
    this.loadCurrentSubscription();
    this.loadSubscriptionHistory();
    this.subscriptionService.getStripeConfig().subscribe({
      next: (cfg) => { this.stripeEnabled = !!cfg?.enabled; },
      error: () => { this.stripeEnabled = false; }
    });
    this.handleStripeReturn();
  }

  private handleStripeReturn(): void {
    const params = this.route.snapshot.queryParamMap;
    const checkout = params.get('checkout');
    const sessionId = params.get('session_id');
    if (checkout === 'cancel') {
      this.snackBar.open('Paiement Stripe annulé', 'Fermer', { duration: 4000 });
      this.router.navigate([], { queryParams: {}, replaceUrl: true });
      return;
    }
    if (checkout === 'success' && sessionId) {
      this.snackBar.open('Confirmation du paiement…', undefined, { duration: 2500 });
      this.subscriptionService.confirmStripeCheckout(sessionId).subscribe({
        next: (res) => {
          if (res?.success) {
            this.snackBar.open(res.message || 'Abonnement Stripe activé', 'OK', { duration: 4500 });
            this.loadCurrentSubscription();
            this.loadSubscriptionHistory();
          } else {
            this.snackBar.open(res?.message || 'Paiement non confirmé', 'Fermer', { duration: 5000 });
          }
          this.router.navigate([], { queryParams: {}, replaceUrl: true });
        },
        error: (err) => {
          this.snackBar.open(err?.error?.message || 'Erreur confirmation Stripe', 'Fermer', { duration: 5000 });
          this.router.navigate([], { queryParams: {}, replaceUrl: true });
        }
      });
    }
  }

  payWithStripe(): void {
    const plan = this.getSelectedPlan();
    if (!plan) {
      this.snackBar.open('Choisissez un plan', 'Fermer', { duration: 3000 });
      return;
    }
    if (!this.stripeEnabled) {
      this.snackBar.open('Stripe non configuré — clés manquantes dans .env', 'Fermer', { duration: 4500 });
      return;
    }
    this.stripeCheckoutLoading = true;
    this.subscriptionService.createStripeCheckout(
      plan.id,
      this.currentUser?.email,
      this.currentUser?.id
    ).subscribe({
      next: (res) => {
        this.stripeCheckoutLoading = false;
        if (res?.url) {
          window.location.href = res.url;
        } else {
          this.snackBar.open('Session Stripe invalide', 'Fermer', { duration: 4000 });
        }
      },
      error: (err) => {
        this.stripeCheckoutLoading = false;
        const msg = err?.error?.message || 'Impossible de démarrer Stripe Checkout';
        this.snackBar.open(msg, 'Fermer', { duration: 5000 });
      }
    });
  }

  loadCurrentSubscription(): void {
    this.loading = true;
    this.subscriptionService.getSubscriptionStatus().subscribe({
      next: (subscription) => {
        this.currentSubscription = subscription;
        this.loading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement de l\'abonnement:', error);
        this.snackBar.open('Erreur lors du chargement de l\'abonnement', 'Fermer', {
          duration: 3000
        });
        this.loading = false;
      }
    });
  }

  loadSubscriptionHistory(): void {
    this.historyLoading = true;
    this.subscriptionService.getSubscriptionHistory().subscribe({
      next: (history) => {
        this.subscriptionHistory = history;
        this.historyLoading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement de l\'historique:', error);
        this.snackBar.open('Erreur lors du chargement de l\'historique', 'Fermer', {
          duration: 3000
        });
        this.historyLoading = false;
      }
    });
  }

  selectPlan(planId: string): void {
    this.subscriptionForm.patchValue({ planId });
  }

  isPlanSelected(planId: string): boolean {
    return this.subscriptionForm.get('planId')?.value === planId;
  }

  getSelectedPlan(): any {
    const planId = this.subscriptionForm.get('planId')?.value;
    return this.subscriptionPlans.find(plan => plan.id === planId);
  }

  subscribe(): void {
    if (this.subscriptionForm.valid) {
      this.processingPayment = true;
      
      const subscriptionData = {
        planId: this.subscriptionForm.get('planId')?.value,
        paymentMethod: this.subscriptionForm.get('paymentMethod')?.value,
        phoneNumber: this.subscriptionForm.get('phoneNumber')?.value
      };

      this.subscriptionService.subscribe(subscriptionData).subscribe({
        next: (response) => {
          this.processingPayment = false;
          
          if (response.success) {
            this.snackBar.open('Abonnement activé avec succès !', 'Fermer', {
              duration: 5000
            });
            
            // Reload subscription data
            this.loadCurrentSubscription();
            this.loadSubscriptionHistory();
            
            // Reset form
            this.subscriptionForm.reset();
          } else {
            this.snackBar.open(response.message || 'Erreur lors de l\'abonnement', 'Fermer', {
              duration: 5000
            });
          }
        },
        error: (error) => {
          console.error('Erreur lors de l\'abonnement:', error);
          this.snackBar.open('Erreur lors de l\'abonnement', 'Fermer', {
            duration: 5000
          });
          this.processingPayment = false;
        }
      });
    } else {
      this.markFormGroupTouched();
    }
  }

  cancelSubscription(): void {
    if (confirm('Êtes-vous sûr de vouloir annuler votre abonnement ?')) {
      this.loading = true;
      
      this.subscriptionService.cancelSubscription().subscribe({
        next: (response) => {
          this.loading = false;
          
          if (response.success) {
            this.snackBar.open('Abonnement annulé avec succès', 'Fermer', {
              duration: 5000
            });
            
            // Reload subscription data
            this.loadCurrentSubscription();
            this.loadSubscriptionHistory();
          } else {
            this.snackBar.open(response.message || 'Erreur lors de l\'annulation', 'Fermer', {
              duration: 5000
            });
          }
        },
        error: (error) => {
          console.error('Erreur lors de l\'annulation:', error);
          this.snackBar.open('Erreur lors de l\'annulation', 'Fermer', {
            duration: 5000
          });
          this.loading = false;
        }
      });
    }
  }

  renewSubscription(): void {
    this.subscriptionForm.patchValue({
      planId: this.currentSubscription?.planId || 'PREMIUM_MONTHLY'
    });
    
    // Scroll to subscription form
    document.getElementById('subscription-form')?.scrollIntoView({ 
      behavior: 'smooth' 
    });
  }

  markFormGroupTouched(): void {
    Object.keys(this.subscriptionForm.controls).forEach(key => {
      const control = this.subscriptionForm.get(key);
      control?.markAsTouched();
    });
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.subscriptionForm.get(fieldName);
    return field ? field.invalid && (field.dirty || field.touched) : false;
  }

  getFieldError(fieldName: string): string {
    const field = this.subscriptionForm.get(fieldName);
    if (field?.errors) {
      if (field.errors['required']) return 'Ce champ est requis';
      if (field.errors['pattern']) return 'Format invalide';
      if (field.errors['requiredTrue']) return 'Vous devez accepter les conditions';
    }
    return '';
  }

  formatDate(date: string): string {
    return new Date(date).toLocaleDateString('fr-FR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric'
    });
  }

  formatPrice(price: number): string {
    if (price === 0) {
      return 'Gratuit';
    }
    return price.toLocaleString('fr-FR', { style: 'currency', currency: 'EUR' });
  }

  getSubscriptionStatusLabel(status: string): string {
    switch (status) {
      case 'ACTIVE': return 'Actif';
      case 'EXPIRED': return 'Expiré';
      case 'CANCELLED': return 'Annulé';
      case 'PENDING': return 'En attente';
      default: return status;
    }
  }

  getSubscriptionStatusColor(status: string): string {
    switch (status) {
      case 'ACTIVE': return 'success';
      case 'EXPIRED': return 'warn';
      case 'CANCELLED': return 'warn';
      case 'PENDING': return 'accent';
      default: return 'primary';
    }
  }

  isSubscriptionActive(): boolean {
    return this.currentSubscription?.status === 'ACTIVE';
  }

  isSubscriptionExpired(): boolean {
    return this.currentSubscription?.status === 'EXPIRED';
  }

  getDaysRemaining(): number {
    if (!this.currentSubscription?.expiryDate) return 0;
    
    const expiry = new Date(this.currentSubscription.expiryDate);
    const today = new Date();
    const diffTime = expiry.getTime() - today.getTime();
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    
    return Math.max(0, diffDays);
  }

  getPaymentMethodIcon(method: string): string {
    const paymentMethod = this.paymentMethods.find(pm => pm.value === method);
    return paymentMethod ? paymentMethod.icon : 'payment';
  }

  getPaymentMethodLabel(method: string): string {
    const paymentMethod = this.paymentMethods.find(pm => pm.value === method);
    return paymentMethod ? paymentMethod.label : method;
  }
} 