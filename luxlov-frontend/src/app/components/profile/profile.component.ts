import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { AuthService } from '../../services/auth.service';
import { User } from '../../../common/model/User';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class ProfileComponent implements OnInit {
  profileForm: FormGroup;
  currentUser: User | null = null;
  loading = false;
  editing = false;
  uploadingPhoto = false;
  selectedFile: File | null = null;
  previewUrl: string | null = null;

  // Form fields
  interests = [
    'Musique', 'Sport', 'Voyage', 'Cuisine', 'Lecture', 'Cinéma',
    'Art', 'Technologie', 'Mode', 'Photographie', 'Danse', 'Jeux vidéo',
    'Nature', 'Fitness', 'Yoga', 'Méditation', 'Café', 'Théâtre',
    'Festivals', 'Randonnée', 'Plage', 'Montagne', 'Ville', 'Campagne'
  ];

  genders = [
    { value: 'MALE', label: 'Homme' },
    { value: 'FEMALE', label: 'Femme' },
    { value: 'OTHER', label: 'Autre' }
  ];

  subscriptionTypes = [
    { value: 'FREE', label: 'Gratuit' },
    { value: 'PREMIUM', label: 'Premium (10,000 FCFA)' }
  ];

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService,
    private snackBar: MatSnackBar,
    private dialog: MatDialog
  ) {
    this.profileForm = this.formBuilder.group({
      firstName: ['', [Validators.required, Validators.minLength(2)]],
      lastName: ['', [Validators.required, Validators.minLength(2)]],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^(\+225|225)?[0-9]{10}$/)]],
      birthDate: ['', Validators.required],
      gender: ['', Validators.required],
      location: ['', Validators.required],
      occupation: [''],
      education: [''],
      bio: ['', [Validators.maxLength(500)]],
      interests: [[]],
      photos: [[]],
      subscriptionType: ['FREE']
    });
  }

  ngOnInit(): void {
    this.loadCurrentUser();
  }

  loadCurrentUser(): void {
    this.currentUser = this.authService.getCurrentUser();
    if (this.currentUser) {
      this.populateForm();
    }
  }

  populateForm(): void {
    if (this.currentUser) {
      this.profileForm.patchValue({
        firstName: this.currentUser.firstName,
        lastName: this.currentUser.lastName,
        email: this.currentUser.email,
        phoneNumber: this.currentUser.phoneNumber,
        birthDate: this.currentUser.birthDate,
        gender: this.currentUser.gender,
        location: this.currentUser.location,
        occupation: this.currentUser.occupation || '',
        education: this.currentUser.education || '',
        bio: this.currentUser.bio || '',
        interests: this.currentUser.interests || [],
        photos: this.currentUser.photos || [],
        subscriptionType: this.currentUser.subscriptionType
      });
    }
  }

  toggleEdit(): void {
    this.editing = !this.editing;
    if (!this.editing) {
      this.populateForm(); // Reset form to original values
    }
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      // Validate file type
      if (!file.type.startsWith('image/')) {
        this.snackBar.open('Veuillez sélectionner une image', 'Fermer', {
          duration: 3000
        });
        return;
      }

      // Validate file size (max 5MB)
      if (file.size > 5 * 1024 * 1024) {
        this.snackBar.open('L\'image doit faire moins de 5MB', 'Fermer', {
          duration: 3000
        });
        return;
      }

      this.selectedFile = file;
      this.createPreview();
    }
  }

  createPreview(): void {
    if (this.selectedFile) {
      const reader = new FileReader();
      reader.onload = (e: any) => {
        this.previewUrl = e.target.result;
      };
      reader.readAsDataURL(this.selectedFile);
    }
  }

  uploadPhoto(): void {
    if (!this.selectedFile) return;

    this.uploadingPhoto = true;
    // Simulate photo upload - in real app, you'd upload to server
    setTimeout(() => {
      if (this.previewUrl) {
        const currentPhotos = this.profileForm.get('photos')?.value || [];
        this.profileForm.patchValue({
          photos: [...currentPhotos, this.previewUrl]
        });
      }
      
      this.selectedFile = null;
      this.previewUrl = null;
      this.uploadingPhoto = false;
      this.snackBar.open('Photo ajoutée avec succès', 'Fermer', {
        duration: 3000
      });
    }, 1000);
  }

  removePhoto(index: number): void {
    const currentPhotos = this.profileForm.get('photos')?.value || [];
    currentPhotos.splice(index, 1);
    this.profileForm.patchValue({ photos: currentPhotos });
  }

  toggleInterest(interest: string): void {
    const currentInterests = this.profileForm.get('interests')?.value || [];
    const index = currentInterests.indexOf(interest);
    
    if (index > -1) {
      currentInterests.splice(index, 1);
    } else {
      if (currentInterests.length < 5) {
        currentInterests.push(interest);
      } else {
        this.snackBar.open('Vous pouvez sélectionner maximum 5 centres d\'intérêt', 'Fermer', {
          duration: 3000
        });
        return;
      }
    }
    
    this.profileForm.patchValue({ interests: currentInterests });
  }

  isInterestSelected(interest: string): boolean {
    const currentInterests = this.profileForm.get('interests')?.value || [];
    return currentInterests.includes(interest);
  }

  saveProfile(): void {
    if (this.profileForm.valid) {
      this.loading = true;
      
      const profileData = this.profileForm.value;
      
      this.authService.updateProfile(profileData).subscribe({
        next: (updatedUser) => {
          this.currentUser = updatedUser;
          this.editing = false;
          this.loading = false;
          this.snackBar.open('Profil mis à jour avec succès', 'Fermer', {
            duration: 3000
          });
        },
        error: (error) => {
          console.error('Erreur lors de la mise à jour du profil:', error);
          this.snackBar.open('Erreur lors de la mise à jour du profil', 'Fermer', {
            duration: 3000
          });
          this.loading = false;
        }
      });
    } else {
      this.markFormGroupTouched();
    }
  }

  markFormGroupTouched(): void {
    Object.keys(this.profileForm.controls).forEach(key => {
      const control = this.profileForm.get(key);
      control?.markAsTouched();
    });
  }

  getAge(birthDate: string): number {
    const birth = new Date(birthDate);
    const today = new Date();
    let age = today.getFullYear() - birth.getFullYear();
    const monthDiff = today.getMonth() - birth.getMonth();
    
    if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
      age--;
    }
    
    return age;
  }

  getProfileImage(): string {
    if (this.currentUser?.photos && this.currentUser.photos.length > 0) {
      return this.currentUser.photos[0];
    }
    return 'assets/default-profile.jpg';
  }

  getGenderLabel(gender: string): string {
    const genderObj = this.genders.find(g => g.value === gender);
    return genderObj ? genderObj.label : gender;
  }

  getSubscriptionLabel(subscriptionType: string): string {
    const subscriptionObj = this.subscriptionTypes.find(s => s.value === subscriptionType);
    return subscriptionObj ? subscriptionObj.label : subscriptionType;
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.profileForm.get(fieldName);
    return field ? field.invalid && (field.dirty || field.touched) : false;
  }

  getFieldError(fieldName: string): string {
    const field = this.profileForm.get(fieldName);
    if (field?.errors) {
      if (field.errors['required']) return 'Ce champ est requis';
      if (field.errors['email']) return 'Email invalide';
      if (field.errors['minlength']) return `Minimum ${field.errors['minlength'].requiredLength} caractères`;
      if (field.errors['maxlength']) return `Maximum ${field.errors['maxlength'].requiredLength} caractères`;
      if (field.errors['pattern']) return 'Format invalide';
    }
    return '';
  }

  logout(): void {
    this.authService.logout();
  }
} 