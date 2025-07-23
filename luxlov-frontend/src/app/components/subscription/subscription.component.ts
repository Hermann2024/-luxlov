import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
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

  // Payment methods
  paymentMethods = [
    { value: 'MOOV_MONEY', label: 'Moov Money', icon: 'phone_android' },
    { value: 'MTN_MOBILE_MONEY', label: 'MTN Mobile Money', icon: 'phone_android' },
    { value: 'ORANGE_MONEY', label: 'Orange Money', icon: 'phone_android' },
    { value: 'WAVE', label: 'Wave', icon: 'account_balance_wallet' },
    { value: 'CARD', label: 'Carte bancaire', icon: 'credit_card' }
  ];

  // Subscription plans
  subscriptionPlans = [
    {
      id: 'PREMIUM_MONTHLY',
      name: 'Premium Mensuel',
      price: 10000,
      currency: 'FCFA',
      duration: '1 mois',
      features: [
        'Profils illimités',
        'Messages illimités',
        'Voir qui vous a liké',
        'Annuler le dernier swipe',
        'Boost de profil',
        'Pas de publicités'
      ],
      popular: false
    },
    {
      id: 'PREMIUM_QUARTERLY',
      name: 'Premium Trimestriel',
      price: 25000,
      currency: 'FCFA',
      duration: '3 mois',
      features: [
        'Tous les avantages Premium',
        'Économisez 17%',
        'Accès prioritaire au support'
      ],
      popular: true
    },
    {
      id: 'PREMIUM_YEARLY',
      name: 'Premium Annuel',
      price: 80000,
      currency: 'FCFA',
      duration: '12 mois',
      features: [
        'Tous les avantages Premium',
        'Économisez 33%',
        'Accès prioritaire au support',
        'Fonctionnalités exclusives'
      ],
      popular: false
    }
  ];

  constructor(
    private formBuilder: FormBuilder,
    private subscriptionService: SubscriptionService,
    private authService: AuthService,
    private snackBar: MatSnackBar,
    private dialog: MatDialog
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
    this.loadCurrentSubscription();
    this.loadSubscriptionHistory();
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
    return price.toLocaleString('fr-FR') + ' FCFA';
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