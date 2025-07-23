import { Component, OnInit, OnDestroy } from '@angular/core';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { MatchingService } from '../../services/matching.service';
import { AuthService } from '../../services/auth.service';
import { User } from '../../../common/model/User';
import { Match } from '../../../common/model/Match';

@Component({
  selector: 'app-swipe',
  templateUrl: './swipe.component.html',
  styleUrls: ['./swipe.component.css']
})
export class SwipeComponent implements OnInit, OnDestroy {
  currentProfile: User | null = null;
  profiles: User[] = [];
  loading = false;
  currentIndex = 0;
  isDragging = false;
  startX = 0;
  currentX = 0;
  transformX = 0;
  rotation = 0;

  constructor(
    private matchingService: MatchingService,
    private authService: AuthService,
    private router: Router,
    private snackBar: MatSnackBar,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    this.loadProfiles();
  }

  ngOnDestroy(): void {
    // Cleanup if needed
  }

  loadProfiles(): void {
    this.loading = true;
    this.matchingService.getProfiles().subscribe({
      next: (profiles) => {
        this.profiles = profiles;
        this.currentIndex = 0;
        this.updateCurrentProfile();
        this.loading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des profils:', error);
        this.snackBar.open('Erreur lors du chargement des profils', 'Fermer', {
          duration: 3000
        });
        this.loading = false;
      }
    });
  }

  updateCurrentProfile(): void {
    if (this.profiles.length > 0 && this.currentIndex < this.profiles.length) {
      this.currentProfile = this.profiles[this.currentIndex];
    } else {
      this.currentProfile = null;
    }
  }

  onMouseDown(event: MouseEvent): void {
    this.isDragging = true;
    this.startX = event.clientX;
    this.currentX = event.clientX;
    document.addEventListener('mousemove', this.onMouseMove.bind(this));
    document.addEventListener('mouseup', this.onMouseUp.bind(this));
  }

  onTouchStart(event: TouchEvent): void {
    this.isDragging = true;
    this.startX = event.touches[0].clientX;
    this.currentX = event.touches[0].clientX;
  }

  onTouchMove(event: TouchEvent): void {
    if (this.isDragging) {
      this.currentX = event.touches[0].clientX;
      this.updateTransform();
    }
  }

  onTouchEnd(): void {
    if (this.isDragging) {
      this.handleSwipe();
    }
  }

  onMouseMove(event: MouseEvent): void {
    if (this.isDragging) {
      this.currentX = event.clientX;
      this.updateTransform();
    }
  }

  onMouseUp(): void {
    if (this.isDragging) {
      this.handleSwipe();
    }
    document.removeEventListener('mousemove', this.onMouseMove.bind(this));
    document.removeEventListener('mouseup', this.onMouseUp.bind(this));
  }

  updateTransform(): void {
    const deltaX = this.currentX - this.startX;
    this.transformX = deltaX;
    this.rotation = deltaX * 0.1; // Rotation based on drag distance
  }

  handleSwipe(): void {
    const deltaX = this.currentX - this.startX;
    const threshold = 100; // Minimum distance for swipe

    if (Math.abs(deltaX) > threshold) {
      if (deltaX > 0) {
        this.like();
      } else {
        this.dislike();
      }
    } else {
      // Reset position if not enough distance
      this.resetPosition();
    }

    this.isDragging = false;
  }

  resetPosition(): void {
    this.transformX = 0;
    this.rotation = 0;
  }

  like(): void {
    if (!this.currentProfile) return;

    this.matchingService.swipe(this.currentProfile.id, 'LIKE').subscribe({
      next: (response) => {
        if (response.isMatch) {
          this.showMatchDialog(this.currentProfile!);
        }
        this.nextProfile();
      },
      error: (error) => {
        console.error('Erreur lors du like:', error);
        this.snackBar.open('Erreur lors du like', 'Fermer', { duration: 3000 });
      }
    });
  }

  dislike(): void {
    if (!this.currentProfile) return;

    this.matchingService.swipe(this.currentProfile.id, 'DISLIKE').subscribe({
      next: () => {
        this.nextProfile();
      },
      error: (error) => {
        console.error('Erreur lors du dislike:', error);
        this.snackBar.open('Erreur lors du dislike', 'Fermer', { duration: 3000 });
      }
    });
  }

  nextProfile(): void {
    this.currentIndex++;
    this.resetPosition();
    this.updateCurrentProfile();
  }

  showMatchDialog(matchedUser: User): void {
    const dialogRef = this.dialog.open(MatchDialogComponent, {
      width: '400px',
      data: { matchedUser }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result === 'chat') {
        this.router.navigate(['/chat']);
      }
    });
  }

  getProfileImage(): string {
    if (this.currentProfile?.photos && this.currentProfile.photos.length > 0) {
      return this.currentProfile.photos[0];
    }
    return 'assets/default-profile.jpg';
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
}

// Match Dialog Component
@Component({
  selector: 'app-match-dialog',
  template: `
    <div class="match-dialog">
      <h2 mat-dialog-title>🎉 Nouveau Match !</h2>
      <mat-dialog-content>
        <div class="match-content">
          <img [src]="data.matchedUser.photos?.[0] || 'assets/default-profile.jpg'" 
               [alt]="data.matchedUser.firstName" class="match-avatar">
          <p>Vous avez matché avec <strong>{{ data.matchedUser.firstName }}</strong> !</p>
          <p>Commencez une conversation dès maintenant !</p>
        </div>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button mat-button mat-dialog-close>Continuer à swiper</button>
        <button mat-raised-button color="primary" [mat-dialog-close]="'chat'">
          Commencer à chatter
        </button>
      </mat-dialog-actions>
    </div>
  `,
  styles: [`
    .match-dialog {
      text-align: center;
      padding: 20px;
    }
    .match-content {
      margin: 20px 0;
    }
    .match-avatar {
      width: 100px;
      height: 100px;
      border-radius: 50%;
      object-fit: cover;
      margin-bottom: 15px;
    }
  `]
})
export class MatchDialogComponent {
  constructor(
    public dialogRef: MatDialogRef<MatchDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { matchedUser: User }
  ) {}
} 