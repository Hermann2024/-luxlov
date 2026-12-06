import { Component, OnInit } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  template: `
    <div class="app-shell"
         [class.full-bleed]="isFullBleed"
         [class.logged-in]="isLoggedIn"
         [class.immersive]="isImmersive"
         [class.chat-mode]="isChat">
      <div class="shell-atmosphere" aria-hidden="true" *ngIf="isLoggedIn && !isFullBleed">
        <span class="orb o1"></span>
        <span class="orb o2"></span>
        <span class="orb o3"></span>
        <span class="silk"></span>
      </div>
      <app-navbar *ngIf="isLoggedIn && !isFullBleed"></app-navbar>
      <main class="main-content"
            [class.padded]="isLoggedIn && !isFullBleed && !isImmersive">
        <router-outlet></router-outlet>
      </main>
    </div>
  `,
  styles: [`
    :host {
      display: block;
      min-height: 100%;
    }

    .app-shell {
      position: relative;
      min-height: 100vh;
      min-height: 100dvh;
      display: flex;
      flex-direction: column;
      isolation: isolate;
    }

    .shell-atmosphere {
      position: fixed;
      inset: 0;
      pointer-events: none;
      z-index: 0;
      overflow: hidden;
    }

    .orb {
      position: absolute;
      border-radius: 50%;
      filter: blur(40px);
      opacity: 0.55;
      animation: velvetShimmer 8s ease-in-out infinite;
    }

    .o1 {
      width: 280px;
      height: 280px;
      top: 8%;
      left: -4%;
      background: rgba(232, 90, 143, 0.22);
    }

    .o2 {
      width: 220px;
      height: 220px;
      top: 18%;
      right: -3%;
      background: rgba(212, 165, 90, 0.18);
      animation-delay: 1.5s;
    }

    .o3 {
      width: 320px;
      height: 320px;
      bottom: -8%;
      left: 35%;
      background: rgba(196, 74, 114, 0.12);
      animation-delay: 3s;
    }

    .silk {
      position: absolute;
      inset: 0;
      background:
        linear-gradient(125deg, transparent 40%, rgba(255, 255, 255, 0.18) 50%, transparent 60%);
      opacity: 0.5;
    }

    .main-content {
      position: relative;
      z-index: 1;
      flex: 1;
      width: 100%;
      min-height: 0;
    }

    .main-content.padded {
      padding: 1.75rem clamp(1rem, 3vw, 2.25rem) 3rem;
      max-width: 1180px;
      margin: 0 auto;
      width: 100%;
    }

    .full-bleed .main-content {
      max-width: none;
      padding: 0;
      margin: 0;
    }

    .immersive:not(.chat-mode) .main-content {
      max-width: none;
      padding: 0;
      margin: 0;
      height: calc(100dvh - var(--nav-h, 64px));
      overflow-y: auto;
      overflow-x: hidden;
      -webkit-overflow-scrolling: touch;
    }

    .chat-mode .main-content {
      max-width: none;
      padding: 0;
      margin: 0;
      height: calc(100dvh - var(--nav-h, 64px));
      overflow: hidden;
    }

    .logged-in:not(.full-bleed) {
      background: transparent;
    }
  `]
})
export class AppComponent implements OnInit {
  isLoggedIn = false;
  isFullBleed = false;
  isImmersive = false;
  isChat = false;

  private fullBleedRoutes = ['/', '/login', '/register'];

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.authService.currentUser.subscribe(user => {
      this.isLoggedIn = !!user;
    });

    this.updateLayout(this.router.url);

    this.router.events.pipe(
      filter((e): e is NavigationEnd => e instanceof NavigationEnd)
    ).subscribe((e) => {
      this.updateLayout(e.urlAfterRedirects);
    });
  }

  private updateLayout(url: string): void {
    const path = url.split('?')[0];
    this.isFullBleed = this.fullBleedRoutes.includes(path) || path === '';
    this.isChat = path === '/chat' || path.startsWith('/chat/');
    this.isImmersive = path === '/swipe' || this.isChat;
  }
}
