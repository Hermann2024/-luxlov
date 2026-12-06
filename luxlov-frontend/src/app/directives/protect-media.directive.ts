import { Directive, ElementRef, HostListener, Input, OnChanges, Renderer2 } from '@angular/core';
import { PrivacyService } from '../services/privacy.service';

/**
 * Empêche (faiblement) le clic droit / drag sur les médias sensibles
 * et applique un flou CSS + filigrane optionnel.
 */
@Directive({
  selector: '[appProtectMedia]'
})
export class ProtectMediaDirective implements OnChanges {
  @Input('appProtectMedia') blurred = false;
  @Input() protectWatermark = '';
  @Input() protectBlurPx = 18;

  private watermarkEl: HTMLElement | null = null;

  constructor(
    private el: ElementRef<HTMLElement>,
    private renderer: Renderer2,
    private privacy: PrivacyService
  ) {
    this.renderer.setStyle(this.el.nativeElement, 'user-select', 'none');
    this.renderer.setStyle(this.el.nativeElement, '-webkit-user-drag', 'none');
  }

  ngOnChanges(): void {
    this.applyBlur();
    this.applyWatermark();
  }

  @HostListener('contextmenu', ['$event'])
  onContextMenu(event: Event): void {
    if (this.privacy.settings.blockSaveGestures) {
      event.preventDefault();
    }
  }

  @HostListener('dragstart', ['$event'])
  onDragStart(event: Event): void {
    if (this.privacy.settings.blockSaveGestures) {
      event.preventDefault();
    }
  }

  private applyBlur(): void {
    const node = this.el.nativeElement;
    if (this.blurred) {
      const px = Math.min(52, Math.max(28, this.protectBlurPx || this.privacy.settings.blurStrength || 36));
      // Pas de transform:scale ici — ça fait « nager » le flou au scroll de la page.
      // Le zoom anti-bords est géré en CSS (taille + overflow).
      this.renderer.addClass(node, 'privacy-blur');
      this.renderer.setStyle(node, 'filter', `blur(${px}px) brightness(0.88) saturate(1.05)`);
      this.renderer.removeStyle(node, 'transform');
    } else {
      this.renderer.removeClass(node, 'privacy-blur');
      this.renderer.removeStyle(node, 'filter');
      this.renderer.removeStyle(node, 'transform');
    }
  }

  private applyWatermark(): void {
    const host = this.el.nativeElement.parentElement;
    if (!host) {
      return;
    }

    if (this.watermarkEl) {
      this.renderer.removeChild(host, this.watermarkEl);
      this.watermarkEl = null;
    }

    if (!this.protectWatermark || !this.privacy.settings.viewerWatermark || this.blurred) {
      return;
    }

    const style = getComputedStyle(host);
    if (style.position === 'static') {
      this.renderer.setStyle(host, 'position', 'relative');
    }

    this.watermarkEl = this.renderer.createElement('div');
    this.renderer.addClass(this.watermarkEl, 'media-watermark');
    this.renderer.setProperty(this.watermarkEl, 'textContent', this.protectWatermark);
    this.renderer.appendChild(host, this.watermarkEl);
  }
}
