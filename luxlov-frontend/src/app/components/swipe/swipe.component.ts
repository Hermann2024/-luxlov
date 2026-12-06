import { Component, OnInit, OnDestroy, HostListener } from '@angular/core';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { MatchingService } from '../../services/matching.service';
import { ChatService } from '../../services/chat.service';
import { AuthService } from '../../services/auth.service';
import { PrivacyService } from '../../services/privacy.service';
import { LocationService, GeoPoint } from '../../services/location.service';
import { User } from '../../../common/model/User';
import { MatchDialogComponent } from './match-dialog.component';
import { of } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';

@Component({
  selector: 'app-swipe',
  templateUrl: './swipe.component.html',
  styleUrls: ['./swipe.component.css']
})
export class SwipeComponent implements OnInit, OnDestroy {
  currentProfile: any = null;
  nextProfile: any = null;
  profiles: any[] = [];
  loading = false;
  currentIndex = 0;
  photoIndex = 0;
  isDragging = false;
  /** null = pas encore décidé ; 'x' = swipe ; 'y' = scroll page */
  dragAxis: 'x' | 'y' | null = null;
  startX = 0;
  startY = 0;
  currentX = 0;
  transformX = 0;
  rotation = 0;
  history: any[] = [];
  exiting: 'left' | 'right' | 'up' | null = null;
  showInfo = false;
  private moveHandler = (e: MouseEvent) => this.onMouseMove(e);
  private upHandler = () => this.onMouseUp();

  private demoProfiles = [
    {
      id: 101,
      firstName: 'Camille',
      lastName: 'M.',
      dateOfBirth: '1996-04-12',
      city: 'Paris',
      distanceKm: 3,
      verified: true,
      online: true,
      occupation: 'Architecte',
      bio: 'Soirs discrets, cocktails bas, zéro lendemain trop long.',
      interests: ['Art', 'Voyage', 'Vin', 'Jazz'],
      photos: [
        'https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80',
        'https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80',
        'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=900&q=80'
      ]
    },
    {
      id: 102,
      firstName: 'Léa',
      lastName: 'R.',
      dateOfBirth: '1994-09-03',
      city: 'Lyon',
      distanceKm: 8,
      verified: true,
      online: true,
      occupation: 'Avocate',
      bio: 'Entre deux rendez-vous. Discrétion obligatoire.',
      interests: ['Mode', 'Café', 'Cinéma'],
      photos: [
        'https://images.unsplash.com/photo-1487412720507-e7ab37603c6f?auto=format&fit=crop&w=900&q=80',
        'https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=900&q=80'
      ]
    },
    {
      id: 103,
      firstName: 'Inès',
      lastName: 'B.',
      dateOfBirth: '1998-01-22',
      city: 'Bordeaux',
      distanceKm: 12,
      verified: false,
      online: true,
      occupation: 'Photographe',
      bio: 'Lumière douce, hôtels calmes, conversations franches.',
      interests: ['Photographie', 'Plage', 'Danse', 'Voyage'],
      photos: [
        'https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=900&q=80',
        'https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80'
      ]
    },
    {
      id: 104,
      firstName: 'Nora',
      lastName: 'K.',
      dateOfBirth: '1992-07-18',
      city: 'Nice',
      distanceKm: 5,
      verified: true,
      online: true,
      occupation: 'Entrepreneure',
      bio: 'Je préfère un regard franc à dix messages vides.',
      interests: ['Sport', 'Business', 'Théâtre'],
      photos: [
        'https://images.unsplash.com/photo-1531746020798-e6953c6e8e04?auto=format&fit=crop&w=900&q=80',
        'https://images.unsplash.com/photo-1502823403499-6ccfcf4fb453?auto=format&fit=crop&w=900&q=80',
        'https://images.unsplash.com/photo-1544005313-94ddf0286db2?auto=format&fit=crop&w=900&q=80'
      ]
    },
    {
      id: 105,
      firstName: 'Chloé',
      lastName: 'D.',
      dateOfBirth: '1997-11-09',
      city: 'Marseille',
      distanceKm: 15,
      verified: false,
      online: true,
      occupation: 'Designer',
      bio: 'Curieuse, affamée de moments intenses et courts.',
      interests: ['Design', 'Musique', 'Festivals', 'Nature'],
      photos: [
        'https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80',
        'https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=900&q=80'
      ]
    }
  ];

  constructor(
    private matchingService: MatchingService,
    private chatService: ChatService,
    private authService: AuthService,
    private privacyService: PrivacyService,
    private locationService: LocationService,
    private router: Router,
    private snackBar: MatSnackBar,
    private dialog: MatDialog
  ) {}

  private viewerGeo: GeoPoint | null = null;

  get photosBlurred(): boolean {
    // Jamais reconnaissable sur le deck — pas de galerie nette
    return true;
  }

  get blurStrength(): number {
    return Math.min(52, Math.max(36, this.privacyService.settings.blurStrength || 40));
  }

  get watermark(): string {
    const user = this.authService.getCurrentUser();
    return this.privacyService.watermarkLabel(user?.email, user?.id);
  }

  ngOnInit(): void {
    this.loadProfiles();
  }

  ngOnDestroy(): void {
    this.detachMouseListeners();
  }

  @HostListener('document:keydown', ['$event'])
  onKeydown(event: KeyboardEvent): void {
    if (!this.currentProfile || this.loading || this.exiting) {
      return;
    }
    if (event.key === 'ArrowLeft') {
      this.dislike();
    } else if (event.key === 'ArrowRight') {
      this.like();
    } else if (event.key === 'ArrowUp') {
      this.superLike();
    } else if (event.key === 'ArrowDown') {
      this.toggleInfo();
    }
  }

  loadProfiles(): void {
    this.loading = true;
    const user = this.authService.getCurrentUser();
    const userCity = user?.city || (user as any)?.location || null;

    this.locationService.resolve(userCity).pipe(
      switchMap((geo) => {
        this.viewerGeo = geo;
        return this.matchingService.getProfiles(0, 80, geo.lat, geo.lng).pipe(
          catchError(() => of([]))
        );
      }),
      catchError(() => of([]))
    ).subscribe({
      next: (profiles) => {
        const list = Array.isArray(profiles) ? profiles : [];
        this.profiles = list.length ? this.normalizeProfiles(list) : this.normalizeProfiles(this.demoProfiles);
        this.currentIndex = 0;
        this.photoIndex = 0;
        this.showInfo = false;
        this.history = [];
        this.updateCurrentProfile();
        this.loading = false;
      },
      error: () => {
        this.profiles = this.normalizeProfiles(this.demoProfiles);
        this.currentIndex = 0;
        this.updateCurrentProfile();
        this.loading = false;
      }
    });
  }

  private normalizeProfiles(list: any[]): any[] {
    return list.map((p, i) => {
      const locked = p.photosLocked !== false;
      // Toujours privilégier les URLs HD (photos), jamais les miniatures floues
      const photos = (p.photos?.length ? p.photos : null)
        || (p.profilePicture ? [p.profilePicture] : null)
        || this.demoProfiles[i % this.demoProfiles.length].photos;
      const dob = p.dateOfBirth || p.birthDate || this.demoProfiles[i % this.demoProfiles.length].dateOfBirth;
      const city = p.city || p.location || 'À proximité';
      let distanceKm = typeof p.distanceKm === 'number' ? p.distanceKm : null;
      if (this.viewerGeo) {
        const coords = (p.latitude != null && p.longitude != null)
          ? { lat: Number(p.latitude), lng: Number(p.longitude) }
          : this.locationService.coordsForCity(city);
        if (coords) {
          distanceKm = this.locationService.distanceKm(this.viewerGeo, coords.lat, coords.lng);
        }
      }
      if (distanceKm == null) {
        distanceKm = 1;
      }
      return {
        ...p,
        photos: [...photos],
        photosLocked: locked,
        dateOfBirth: dob,
        birthDate: dob,
        age: this.getAge(dob),
        city,
        distanceKm,
        verified: p.verified ?? i % 2 === 0,
        online: true,
        interests: p.interests?.length ? p.interests : ['Voyage', 'Café', 'Art'],
        occupation: p.occupation || ''
      };
    }).sort((a, b) => (a.distanceKm || 0) - (b.distanceKm || 0));
  }

  updateCurrentProfile(): void {
    if (this.profiles.length > 0 && this.currentIndex < this.profiles.length) {
      this.currentProfile = this.profiles[this.currentIndex];
      this.nextProfile = this.profiles[this.currentIndex + 1] || null;
      this.photoIndex = 0;
      this.showInfo = false;
    } else {
      this.currentProfile = null;
      this.nextProfile = null;
    }
  }

  get photos(): string[] {
    if (!this.currentProfile) {
      return [];
    }
    // Une seule vignette floutée — pas de galerie exposée
    if (this.currentProfile.profilePicture) {
      return [this.currentProfile.profilePicture];
    }
    if (this.currentProfile.photos?.length) {
      return [this.currentProfile.photos[0]];
    }
    return ['https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80'];
  }

  get currentPhoto(): string {
    return this.photos[0];
  }

  nextPhoto(event?: Event): void {
    event?.stopPropagation();
  }

  prevPhoto(event?: Event): void {
    event?.stopPropagation();
  }

  onCardTap(_event: MouseEvent): void {
    // Galerie désactivée — personnages non reconnaissables
  }

  toggleInfo(): void {
    this.showInfo = !this.showInfo;
  }

  onMouseDown(event: MouseEvent): void {
    if (this.exiting) {
      return;
    }
    this.isDragging = false;
    this.dragAxis = null;
    this.startX = event.clientX;
    this.startY = event.clientY;
    this.currentX = event.clientX;
    document.addEventListener('mousemove', this.moveHandler);
    document.addEventListener('mouseup', this.upHandler);
  }

  onTouchStart(event: TouchEvent): void {
    if (this.exiting) {
      return;
    }
    // Ne pas verrouiller le drag tant que l’axe n’est pas décidé (laisse le scroll fluide)
    this.isDragging = false;
    this.dragAxis = null;
    this.startX = event.touches[0].clientX;
    this.startY = event.touches[0].clientY;
    this.currentX = event.touches[0].clientX;
  }

  onTouchMove(event: TouchEvent): void {
    if (this.exiting) {
      return;
    }

    const x = event.touches[0].clientX;
    const y = event.touches[0].clientY;
    const dx = x - this.startX;
    const dy = y - this.startY;

    if (!this.dragAxis) {
      if (Math.abs(dx) < 10 && Math.abs(dy) < 10) {
        return;
      }
      // Priorité au scroll vertical : ne pas bouger la carte
      this.dragAxis = Math.abs(dy) >= Math.abs(dx) ? 'y' : 'x';
      if (this.dragAxis === 'y') {
        this.isDragging = false;
        this.resetPosition();
        return;
      }
      this.isDragging = true;
    }

    if (this.dragAxis === 'x') {
      event.preventDefault();
      this.isDragging = true;
      this.currentX = x;
      this.updateTransform();
    }
  }

  onTouchEnd(): void {
    if (this.dragAxis === 'x' && this.isDragging) {
      this.handleSwipe();
    } else {
      this.isDragging = false;
      this.dragAxis = null;
      this.resetPosition();
    }
  }

  onMouseMove(event: MouseEvent): void {
    if (!this.isDragging) {
      return;
    }

    const dx = event.clientX - this.startX;
    const dy = event.clientY - this.startY;

    if (!this.dragAxis) {
      if (Math.abs(dx) < 8 && Math.abs(dy) < 8) {
        return;
      }
      this.dragAxis = Math.abs(dy) >= Math.abs(dx) ? 'y' : 'x';
      if (this.dragAxis === 'y') {
        this.isDragging = false;
        this.resetPosition();
        this.detachMouseListeners();
        return;
      }
      this.isDragging = true;
    }

    if (this.dragAxis === 'x') {
      this.isDragging = true;
      this.currentX = event.clientX;
      this.updateTransform();
    }
  }

  onMouseUp(): void {
    if (this.dragAxis === 'x' && this.isDragging) {
      this.handleSwipe();
    } else {
      this.isDragging = false;
      this.dragAxis = null;
      this.resetPosition();
    }
    this.detachMouseListeners();
  }

  private detachMouseListeners(): void {
    document.removeEventListener('mousemove', this.moveHandler);
    document.removeEventListener('mouseup', this.upHandler);
  }

  updateTransform(): void {
    const deltaX = this.currentX - this.startX;
    this.transformX = deltaX;
    this.rotation = deltaX * 0.08;
  }

  handleSwipe(): void {
    const deltaX = this.currentX - this.startX;
    const threshold = 110;

    if (this.dragAxis === 'x' && Math.abs(deltaX) > threshold) {
      if (deltaX > 0) {
        this.like();
      } else {
        this.dislike();
      }
    } else {
      this.resetPosition();
    }

    this.isDragging = false;
    this.dragAxis = null;
  }

  resetPosition(): void {
    this.transformX = 0;
    this.rotation = 0;
  }

  like(): void {
    this.commitSwipe('LIKE', 'right');
  }

  dislike(): void {
    this.commitSwipe('DISLIKE', 'left');
  }

  superLike(): void {
    this.commitSwipe('SUPER_LIKE', 'up');
  }

  private commitSwipe(type: 'LIKE' | 'DISLIKE' | 'SUPER_LIKE', direction: 'left' | 'right' | 'up'): void {
    if (!this.currentProfile || this.exiting) {
      return;
    }

    const profile = this.currentProfile;
    this.exiting = direction;
    this.history.push(profile);

    if (direction === 'right') {
      this.transformX = 480;
      this.rotation = 18;
    } else if (direction === 'left') {
      this.transformX = -480;
      this.rotation = -18;
    } else {
      this.transformX = 0;
      this.rotation = 0;
    }

    this.matchingService.swipe({ targetUserId: profile.id, swipeType: type }).pipe(
      catchError(() => of({
        isMatch: type !== 'DISLIKE' && Math.random() > 0.55,
        matchedUser: { ...profile, photosLocked: false },
        success: true,
        message: ''
      }))
    ).subscribe({
      next: (response) => {
        setTimeout(() => {
          if (response.isMatch) {
            const unlocked = response.matchedUser
              ? { ...profile, ...response.matchedUser, photosLocked: false }
              : { ...profile, photosLocked: false };
            this.showMatchDialog(unlocked);
          }
          this.goToNextProfile();
          this.exiting = null;
        }, 220);
      },
      error: () => {
        this.goToNextProfile();
        this.exiting = null;
      }
    });
  }

  rewind(): void {
    if (!this.history.length || this.exiting) {
      return;
    }
    const prev = this.history.pop();
    this.currentIndex = Math.max(0, this.currentIndex - 1);
    if (this.profiles[this.currentIndex]?.id !== prev.id) {
      this.profiles.splice(this.currentIndex, 0, prev);
    }
    this.updateCurrentProfile();
    this.resetPosition();
    this.snackBar.open('Profil restauré', 'OK', { duration: 1600 });
  }

  boost(): void {
    this.snackBar.open('Boost Veloura — votre profil est mis en avant 30 min', 'OK', {
      duration: 2800
    });
  }

  goToNextProfile(): void {
    this.currentIndex++;
    this.resetPosition();
    this.updateCurrentProfile();
  }

  showMatchDialog(matchedUser: User | any): void {
    // Lance la conversation IA (premier message humain)
    this.chatService.bootstrapMatch({
      profileId: matchedUser.id,
      firstName: matchedUser.firstName,
      occupation: matchedUser.occupation,
      city: matchedUser.city || matchedUser.location,
      bio: matchedUser.bio,
      interests: matchedUser.interests,
      profilePicture: matchedUser.photos?.[0] || matchedUser.profilePicture
    }).subscribe({ error: () => undefined });

    const dialogRef = this.dialog.open(MatchDialogComponent, {
      width: '400px',
      data: { matchedUser }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result === 'chat') {
        this.router.navigate(['/chat'], { queryParams: { matchId: matchedUser.id } });
      }
    });
  }

  getAge(birthDate: string | Date | null | undefined): number | null {
    if (!birthDate) {
      return null;
    }
    let year: number;
    let month: number;
    let day: number;
    if (typeof birthDate === 'string') {
      const m = birthDate.trim().match(/^(\d{4})-(\d{2})-(\d{2})/);
      if (m) {
        year = Number(m[1]);
        month = Number(m[2]) - 1;
        day = Number(m[3]);
      } else {
        const birth = new Date(birthDate);
        if (Number.isNaN(birth.getTime())) {
          return null;
        }
        year = birth.getFullYear();
        month = birth.getMonth();
        day = birth.getDate();
      }
    } else {
      year = birthDate.getFullYear();
      month = birthDate.getMonth();
      day = birthDate.getDate();
    }
    const today = new Date();
    let age = today.getFullYear() - year;
    if (today.getMonth() < month || (today.getMonth() === month && today.getDate() < day)) {
      age--;
    }
    return age > 0 && age < 120 ? age : null;
  }

  displayAge(profile: any): number | null {
    if (profile?.age != null && profile.age > 0) {
      return profile.age;
    }
    return this.getAge(profile?.dateOfBirth || profile?.birthDate);
  }

  nextPhotoPreview(profile: any): string {
    if (profile?.photos?.length) {
      return profile.photos[0];
    }
    return profile?.profilePicture || this.demoProfiles[0].photos[0];
  }

  onPhotoError(): void {
    const fallback = this.demoProfiles[this.currentIndex % this.demoProfiles.length]?.photos?.[0];
    if (fallback && this.currentProfile) {
      const photos = [...(this.currentProfile.photos || [])];
      photos[this.photoIndex] = fallback;
      this.currentProfile = { ...this.currentProfile, photos };
    }
  }
}
