import { Component, OnInit, OnDestroy, HostListener } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-landing',
  templateUrl: './landing.component.html',
  styleUrls: ['./landing.component.css']
})
export class LandingComponent implements OnInit, OnDestroy {
  scrolled = false;
  heroReady = false;
  private revealObserver?: IntersectionObserver;

  /** Services pensés pour les rencontres extraconjugales */
  affairServices = [
    {
      tag: 'Anonymat',
      title: 'Photos floutées jusqu’au match',
      copy: 'Visage non reconnaissable sur le deck. Pas de capture nette pour un SMS « qui c’est ? ».'
    },
    {
      tag: 'Invisible',
      title: 'Mode incognito',
      copy: 'Naviguez sans laisser de trace sur les profils. Vu sans être vu — règle d’or de l’adultère.'
    },
    {
      tag: 'Messagerie',
      title: 'Salon privé chiffré',
      copy: 'Conversations hors des apps familiales. Ton franc, rendez-vous clair, zéro fil WhatsApp croisé.'
    },
    {
      tag: 'Paiement',
      title: 'Facturation discrète',
      copy: 'Libellé bancaire neutre via Stripe. Le relevé ne doit jamais écrire « site de rencontres ».'
    },
    {
      tag: 'Profil',
      title: 'Alias & bio sans lendemain',
      copy: 'Prénom d’emprunt, bio orientée aventure. Rien qui mène à LinkedIn ou Instagram.'
    },
    {
      tag: 'Communauté',
      title: 'Que des ouverts à l’aventure',
      copy: 'Pas de chercheur·se de mariage. Des adultes engagés qui savent ce qu’ils veulent — et ce qu’ils cachent.'
    }
  ];

  /** Illustrations d’ambiance — pas des profils membres réels */
  spiritFaces = [
    {
      image: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=900&q=80',
      caption: 'Regard interdit'
    },
    {
      image: 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=900&q=80',
      caption: 'Hôtel · 16 h'
    },
    {
      image: 'https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80',
      caption: 'Puis la vie reprend'
    }
  ];

  spiritQuotes = [
    {
      text: 'Je ne cherche pas une histoire. Je cherche une parenthèse.',
      cite: '— Membres engagés'
    },
    {
      text: 'Si mon conjoint le savait, ce site n’existerait pas. La discrétion est la règle.',
      cite: '— Membres engagés'
    },
    {
      text: 'Extraconjugal, consentant, sans lendemain — et sans jugement.',
      cite: '— L’esprit Veloura'
    }
  ];

  constructor(
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    if (this.authService.isLoggedIn()) {
      this.router.navigate(['/swipe']);
      return;
    }

    requestAnimationFrame(() => {
      this.heroReady = true;
    });

    setTimeout(() => this.initReveal(), 100);
  }

  ngOnDestroy(): void {
    this.revealObserver?.disconnect();
  }

  @HostListener('window:scroll')
  onScroll(): void {
    this.scrolled = window.scrollY > 40;
  }

  goRegister(gender?: string): void {
    this.router.navigate(['/register'], {
      queryParams: gender ? { gender } : {}
    });
  }

  goLogin(): void {
    this.router.navigate(['/login']);
  }

  scrollTo(id: string): void {
    document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' });
  }

  private initReveal(): void {
    this.revealObserver = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('is-visible');
            this.revealObserver?.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.15, rootMargin: '0px 0px -40px 0px' }
    );

    document.querySelectorAll('.reveal').forEach((el) => {
      this.revealObserver?.observe(el);
    });
  }
}
