import { Component, Inject } from '@angular/core';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { User } from '../../../common/model/User';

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