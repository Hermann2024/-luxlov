import { Component, Inject } from '@angular/core';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { User } from '../../../common/model/User';

@Component({
  selector: 'app-match-dialog',
  template: `
    <div class="match-dialog">
      <div class="glow" aria-hidden="true"></div>
      <p class="eyebrow">Match discret</p>
      <h2>L’aventure peut commencer</h2>
      <div class="avatars">
        <div class="avatar-wrap">
          <img [src]="data.matchedUser.photos?.[0] || data.matchedUser.profilePicture || 'assets/default-profile.jpg'"
               [alt]="data.matchedUser.firstName"
               class="match-avatar" />
          <div class="avatar-veil">
            <mat-icon>visibility_off</mat-icon>
          </div>
        </div>
      </div>
      <p class="lead">
        <strong>{{ data.matchedUser.firstName }}</strong> va t’écrire…
        Hors radar — la suite reste entre vous.
      </p>
      <div class="actions">
        <button type="button" class="ghost" mat-dialog-close>Continuer à swiper</button>
        <button type="button" class="solid" [mat-dialog-close]="'chat'">Ouvrir le chat</button>
      </div>
    </div>
  `,
  styles: [`
    .match-dialog {
      position: relative;
      text-align: center;
      padding: 0.75rem 0.4rem 0.35rem;
      min-width: min(88vw, 340px);
      overflow: hidden;
    }
    .glow {
      position: absolute;
      inset: -20% -10% auto;
      height: 160px;
      background: radial-gradient(circle, rgba(196,74,114,0.28), transparent 70%);
      pointer-events: none;
    }
    .eyebrow {
      margin: 0 0 0.35rem;
      font-size: 0.68rem;
      letter-spacing: 0.18em;
      text-transform: uppercase;
      color: #c44a72;
      font-weight: 600;
    }
    h2 {
      margin: 0 0 1.1rem;
      font-family: 'Cormorant Garamond', serif;
      font-size: 2.15rem;
      font-weight: 500;
      color: #2a1420;
    }
    .avatar-wrap {
      position: relative;
      width: 112px;
      height: 112px;
      margin: 0 auto 0.95rem;
    }
    .match-avatar {
      width: 112px;
      height: 112px;
      border-radius: 12px;
      object-fit: cover;
      filter: blur(18px) saturate(1.05);
      transform: scale(1.08);
      box-shadow: 0 16px 36px rgba(42, 20, 32, 0.2);
      border: 2px solid rgba(196, 74, 114, 0.35);
    }
    .avatar-veil {
      position: absolute;
      inset: 0;
      display: grid;
      place-items: center;
      border-radius: 12px;
      background: rgba(42, 20, 32, 0.28);
      color: #fff;
    }
    .lead {
      margin: 0 0 1.35rem;
      color: rgba(42, 20, 32, 0.7);
      font-size: 0.95rem;
      line-height: 1.45;
    }
    .actions {
      display: flex;
      gap: 0.55rem;
      justify-content: center;
      flex-wrap: wrap;
    }
    .ghost, .solid {
      border-radius: 999px;
      font-family: inherit;
      font-size: 0.88rem;
      padding: 0.72rem 1.2rem;
      cursor: pointer;
    }
    .ghost {
      background: transparent;
      border: 1px solid rgba(42, 20, 32, 0.15);
      color: #2a1420;
    }
    .solid {
      background: linear-gradient(145deg, #c44a72, #8f2d4e);
      border: none;
      color: #fff;
      box-shadow: 0 10px 24px rgba(196, 74, 114, 0.3);
    }
  `]
})
export class MatchDialogComponent {
  constructor(
    public dialogRef: MatDialogRef<MatchDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { matchedUser: User }
  ) {}
}
