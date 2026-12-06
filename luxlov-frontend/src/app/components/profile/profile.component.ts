import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService } from '../../services/auth.service';
import { PrivacyService, PrivacySettings } from '../../services/privacy.service';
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
  previewPhotoIndex = 0;
  privacy: PrivacySettings;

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
    { value: 'MONTHLY', label: 'Élan' },
    { value: 'QUARTERLY', label: 'Passion' },
    { value: 'YEARLY', label: 'Absolu' },
    { value: 'PREMIUM', label: 'Premium' }
  ];

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService,
    private privacyService: PrivacyService,
    private snackBar: MatSnackBar,
    private router: Router
  ) {
    this.privacy = { ...this.privacyService.settings };
    this.profileForm = this.formBuilder.group({
      firstName: ['', [Validators.required, Validators.minLength(2)]],
      lastName: ['', [Validators.required, Validators.minLength(2)]],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^\+?[0-9]{8,15}$/)]],
      birthDate: ['', Validators.required],
      gender: ['', Validators.required],
      location: [''],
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

  get displayAge(): number | null {
    return this.getAge(this.currentUser?.birthDate || this.currentUser?.dateOfBirth || '');
  }

  get displayPlace(): string {
    return this.currentUser?.location || this.currentUser?.city || '';
  }

  loadCurrentUser(): void {
    this.currentUser = this.authService.getCurrentUser();
    if (this.currentUser) {
      this.populateForm();
    }
  }

  populateForm(): void {
    if (!this.currentUser) {
      return;
    }

    this.profileForm.patchValue({
      firstName: this.currentUser.firstName,
      lastName: this.currentUser.lastName,
      email: this.currentUser.email,
      phoneNumber: this.currentUser.phoneNumber,
      birthDate: this.currentUser.birthDate || this.currentUser.dateOfBirth || '',
      gender: this.currentUser.gender,
      location: this.currentUser.location || this.currentUser.city || '',
      occupation: this.currentUser.occupation || '',
      education: this.currentUser.education || '',
      bio: this.currentUser.bio || '',
      interests: this.currentUser.interests || [],
      photos: this.currentUser.photos || [],
      subscriptionType: this.currentUser.subscriptionType || 'FREE'
    });
  }

  toggleEdit(): void {
    this.editing = !this.editing;
    if (!this.editing) {
      this.populateForm();
      this.selectedFile = null;
      this.previewUrl = null;
    }
  }

  savePrivacy(): void {
    this.privacyService.update({ ...this.privacy });
    this.snackBar.open('Préférences de discrétion enregistrées', 'OK', { duration: 1800 });
  }

  async onFileSelected(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) {
      return;
    }

    if (!file.type.startsWith('image/')) {
      this.snackBar.open('Veuillez sélectionner une image', 'Fermer', { duration: 3000 });
      return;
    }

    if (file.size > 5 * 1024 * 1024) {
      this.snackBar.open('L\'image doit faire moins de 5MB', 'Fermer', { duration: 3000 });
      return;
    }

    this.selectedFile = file;
    try {
      this.previewUrl = await this.privacyService.stripExif(file);
      this.snackBar.open('Métadonnées EXIF retirées', 'OK', { duration: 1800 });
    } catch {
      this.createPreview();
    }
  }

  createPreview(): void {
    if (!this.selectedFile) {
      return;
    }
    const reader = new FileReader();
    reader.onload = (e: ProgressEvent<FileReader>) => {
      this.previewUrl = String(e.target?.result || '');
    };
    reader.readAsDataURL(this.selectedFile);
  }

  uploadPhoto(): void {
    if (!this.selectedFile || !this.previewUrl) {
      return;
    }

    this.uploadingPhoto = true;
    setTimeout(() => {
      const currentPhotos = this.profileForm.get('photos')?.value || [];
      this.profileForm.patchValue({
        photos: [...currentPhotos, this.previewUrl]
      });
      this.selectedFile = null;
      this.previewUrl = null;
      this.uploadingPhoto = false;
      this.snackBar.open('Photo ajoutée', 'Fermer', { duration: 2500 });
    }, 600);
  }

  removePhoto(index: number): void {
    const currentPhotos = [...(this.profileForm.get('photos')?.value || [])];
    currentPhotos.splice(index, 1);
    this.profileForm.patchValue({ photos: currentPhotos });
  }

  toggleInterest(interest: string): void {
    if (!this.editing) {
      return;
    }

    const currentInterests = [...(this.profileForm.get('interests')?.value || [])];
    const index = currentInterests.indexOf(interest);

    if (index > -1) {
      currentInterests.splice(index, 1);
    } else if (currentInterests.length < 5) {
      currentInterests.push(interest);
    } else {
      this.snackBar.open('Maximum 5 centres d\'intérêt', 'Fermer', { duration: 2500 });
      return;
    }

    this.profileForm.patchValue({ interests: currentInterests });
  }

  isInterestSelected(interest: string): boolean {
    const currentInterests = this.profileForm.get('interests')?.value || [];
    return currentInterests.includes(interest);
  }

  saveProfile(): void {
    if (!this.profileForm.valid) {
      this.markFormGroupTouched();
      return;
    }

    this.loading = true;
    const profileData = {
      ...this.profileForm.value,
      city: this.profileForm.value.location,
      dateOfBirth: this.formatDate(this.profileForm.value.birthDate)
    };

    this.authService.updateProfile(profileData).subscribe({
      next: (updatedUser) => {
        this.currentUser = {
          ...this.currentUser,
          ...updatedUser,
          location: updatedUser.city || profileData.location,
          birthDate: updatedUser.dateOfBirth || profileData.dateOfBirth
        } as User;
        localStorage.setItem('user', JSON.stringify(this.currentUser));
        this.editing = false;
        this.loading = false;
        this.snackBar.open('Profil mis à jour', 'Fermer', { duration: 2500 });
      },
      error: () => {
        // Fallback local for Docker/demo if API update fails
        this.currentUser = {
          ...(this.currentUser as User),
          ...profileData,
          dateOfBirth: profileData.dateOfBirth,
          birthDate: profileData.dateOfBirth,
          city: profileData.location
        };
        localStorage.setItem('user', JSON.stringify(this.currentUser));
        this.editing = false;
        this.loading = false;
        this.snackBar.open('Profil enregistré localement', 'Fermer', { duration: 2500 });
      }
    });
  }

  private formatDate(value: string | Date): string {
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
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2, '0');
    const d = String(date.getDate()).padStart(2, '0');
    return `${y}-${m}-${d}`;
  }

  markFormGroupTouched(): void {
    Object.keys(this.profileForm.controls).forEach(key => {
      this.profileForm.get(key)?.markAsTouched();
    });
  }

  getAge(birthDate: string): number | null {
    if (!birthDate) {
      return null;
    }
    const birth = new Date(birthDate);
    if (Number.isNaN(birth.getTime())) {
      return null;
    }
    const today = new Date();
    let age = today.getFullYear() - birth.getFullYear();
    const monthDiff = today.getMonth() - birth.getMonth();
    if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
      age--;
    }
    return age;
  }

  getProfileImage(): string {
    return this.previewPhotos[0];
  }

  get previewPhotos(): string[] {
    const fromForm = this.profileForm.get('photos')?.value || [];
    if (fromForm.length) {
      return fromForm;
    }
    if (this.currentUser?.photos?.length) {
      return this.currentUser.photos;
    }
    if (this.currentUser?.profilePicture) {
      return [this.currentUser.profilePicture];
    }
    return ['assets/default-profile.jpg'];
  }

  onPreviewTap(event: MouseEvent): void {
    if (this.previewPhotos.length < 2) {
      return;
    }
    const rect = (event.currentTarget as HTMLElement).getBoundingClientRect();
    const x = event.clientX - rect.left;
    if (x < rect.width / 2) {
      this.previewPhotoIndex = Math.max(0, this.previewPhotoIndex - 1);
    } else {
      this.previewPhotoIndex = Math.min(this.previewPhotos.length - 1, this.previewPhotoIndex + 1);
    }
  }

  getSubscriptionLabel(subscriptionType: string): string {
    const subscriptionObj = this.subscriptionTypes.find(s => s.value === subscriptionType);
    return subscriptionObj ? subscriptionObj.label : subscriptionType;
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.profileForm.get(fieldName);
    return !!(field && field.invalid && (field.dirty || field.touched));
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
    this.router.navigate(['/']);
  }
}
