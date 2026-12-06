import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService, RegisterRequest } from '../../../services/auth.service';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent implements OnInit {
  registerForm: FormGroup;
  loading = false;
  hidePassword = true;
  hideConfirmPassword = true;
  currentStep = 1;
  totalSteps = 3;

  genders = [
    { value: 'MALE', label: 'Homme' },
    { value: 'FEMALE', label: 'Femme' },
    { value: 'OTHER', label: 'Autre' }
  ];

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute,
    private snackBar: MatSnackBar
  ) {
    this.registerForm = this.formBuilder.group({
      // Étape 1: Informations de base
      firstName: ['', [Validators.required, Validators.minLength(2)]],
      lastName: ['', [Validators.required, Validators.minLength(2)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', [Validators.required]],
      
      // Étape 2: Informations personnelles
      phoneNumber: ['', [Validators.required, Validators.pattern(/^\+?[0-9]{8,15}$/)]],
      dateOfBirth: ['', [Validators.required]],
      gender: ['', [Validators.required]],
      interestedIn: ['', [Validators.required]],
      
      // Étape 3: Bio (optionnel)
      bio: ['', [Validators.maxLength(500)]]
    }, { validators: this.passwordMatchValidator });
  }

  ngOnInit(): void {
    if (this.authService.isLoggedIn()) {
      this.router.navigate(['/swipe']);
      return;
    }

    const gender = this.route.snapshot.queryParamMap.get('gender');
    if (gender && ['MALE', 'FEMALE', 'OTHER'].includes(gender)) {
      this.registerForm.patchValue({ gender });
    }
  }

  passwordMatchValidator(form: FormGroup) {
    const password = form.get('password');
    const confirmPassword = form.get('confirmPassword');
    
    if (password && confirmPassword && password.value !== confirmPassword.value) {
      confirmPassword.setErrors({ passwordMismatch: true });
      return { passwordMismatch: true };
    }
    
    return null;
  }

  nextStep(): void {
    if (this.currentStep < this.totalSteps) {
      this.currentStep++;
    }
  }

  previousStep(): void {
    if (this.currentStep > 1) {
      this.currentStep--;
    }
  }

  canProceedToNext(): boolean {
    switch (this.currentStep) {
      case 1:
        return !!(this.registerForm.get('firstName')?.valid &&
               this.registerForm.get('lastName')?.valid &&
               this.registerForm.get('email')?.valid &&
               this.registerForm.get('password')?.valid &&
               this.registerForm.get('confirmPassword')?.valid &&
               !this.registerForm.hasError('passwordMismatch'));
      case 2:
        return !!(this.registerForm.get('phoneNumber')?.valid &&
               this.registerForm.get('dateOfBirth')?.valid &&
               this.registerForm.get('gender')?.valid &&
               this.registerForm.get('interestedIn')?.valid);
      default:
        return true;
    }
  }

  onSubmit(): void {
    if (this.registerForm.valid) {
      this.loading = true;
      const formData = this.registerForm.value;
      
      const registerData: RegisterRequest = {
        firstName: formData.firstName,
        lastName: formData.lastName,
        email: formData.email,
        password: formData.password,
        phoneNumber: formData.phoneNumber,
        dateOfBirth: this.formatDateOfBirth(formData.dateOfBirth),
        gender: formData.gender,
        interestedIn: formData.interestedIn,
        bio: formData.bio || ''
      };

      this.authService.register(registerData).subscribe({
        next: (response) => {
          if (response.success) {
            this.snackBar.open('Inscription réussie ! Vérifiez votre email.', 'Fermer', {
              duration: 5000,
              panelClass: ['success-snackbar']
            });
            this.router.navigate(['/swipe']);
          } else {
            this.snackBar.open(response.message || 'Erreur lors de l\'inscription', 'Fermer', {
              duration: 5000,
              panelClass: ['error-snackbar']
            });
          }
        },
        error: (error) => {
          console.error('Erreur d\'inscription:', error);
          this.snackBar.open('Erreur lors de l\'inscription. Réessayez.', 'Fermer', {
            duration: 5000,
            panelClass: ['error-snackbar']
          });
        },
        complete: () => {
          this.loading = false;
        }
      });
    }
  }

  private formatDateOfBirth(value: string | Date): string {
    if (!value) {
      return '';
    }
    if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value)) {
      return value;
    }
    const date = value instanceof Date ? value : new Date(value);
    if (Number.isNaN(date.getTime())) {
      return String(value);
    }
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  getErrorMessage(field: string): string {
    const control = this.registerForm.get(field);
    if (control?.hasError('required')) {
      return 'Ce champ est obligatoire';
    }
    if (field === 'email' && control?.hasError('email')) {
      return 'Format d\'email invalide';
    }
    if (field === 'password' && control?.hasError('minlength')) {
      return 'Le mot de passe doit contenir au moins 8 caractères';
    }
    if (field === 'confirmPassword' && control?.hasError('passwordMismatch')) {
      return 'Les mots de passe ne correspondent pas';
    }
    if (field === 'phoneNumber' && control?.hasError('pattern')) {
      return 'Format de téléphone invalide';
    }
    if (field === 'firstName' || field === 'lastName') {
      if (control?.hasError('minlength')) {
        return 'Ce champ doit contenir au moins 2 caractères';
      }
    }
    if (field === 'bio' && control?.hasError('maxlength')) {
      return 'La bio ne peut pas dépasser 500 caractères';
    }
    return '';
  }

  navigateToLogin(): void {
    this.router.navigate(['/login']);
  }

  getProgressPercentage(): number {
    return (this.currentStep / this.totalSteps) * 100;
  }
} 