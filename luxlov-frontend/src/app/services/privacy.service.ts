import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export type PhotoRevealMode = 'AFTER_MATCH' | 'AFTER_MUTUAL_UNLOCK' | 'ALWAYS_BLURRED';

export interface PrivacySettings {
  /** Photos du deck floutées jusqu’au match */
  blurUntilMatch: boolean;
  /** Intensité du flou (px) */
  blurStrength: number;
  /** Photos chat masquées jusqu’à révélation volontaire */
  privateChatPhotos: boolean;
  /** Filigrane discret avec l’identité du viewer */
  viewerWatermark: boolean;
  /** Interdit glisser-déposer / menu contextuel sur les photos sensibles */
  blockSaveGestures: boolean;
  /** Mode d’affichage public */
  revealMode: PhotoRevealMode;
}

const STORAGE_KEY = 'veloura_privacy';

const DEFAULTS: PrivacySettings = {
  blurUntilMatch: true,
  blurStrength: 40,
  privateChatPhotos: true,
  viewerWatermark: true,
  blockSaveGestures: true,
  revealMode: 'ALWAYS_BLURRED'
};

@Injectable({ providedIn: 'root' })
export class PrivacyService {
  private readonly settingsSubject = new BehaviorSubject<PrivacySettings>(this.read());
  readonly settings$ = this.settingsSubject.asObservable();

  get settings(): PrivacySettings {
    return this.settingsSubject.value;
  }

  update(partial: Partial<PrivacySettings>): void {
    const next = { ...this.settings, ...partial };
    localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
    this.settingsSubject.next(next);
  }

  /**
   * Ré-encode une image en canvas pour retirer EXIF GPS / métadonnées appareil.
   * Retourne un data URL JPEG (ou l’original si échec).
   */
  async stripExif(file: File, maxEdge = 1600, quality = 0.86): Promise<string> {
    const bitmap = await createImageBitmap(file);
    const scale = Math.min(1, maxEdge / Math.max(bitmap.width, bitmap.height));
    const width = Math.max(1, Math.round(bitmap.width * scale));
    const height = Math.max(1, Math.round(bitmap.height * scale));

    const canvas = document.createElement('canvas');
    canvas.width = width;
    canvas.height = height;
    const ctx = canvas.getContext('2d');
    if (!ctx) {
      return this.fileToDataUrl(file);
    }
    ctx.drawImage(bitmap, 0, 0, width, height);
    bitmap.close();
    return canvas.toDataURL('image/jpeg', quality);
  }

  watermarkLabel(viewerEmail?: string | null, viewerId?: number | null): string {
    const who = viewerEmail || (viewerId != null ? `id:${viewerId}` : 'membre');
    const day = new Date().toISOString().slice(0, 10);
    return `Veloura · ${who} · ${day}`;
  }

  private read(): PrivacySettings {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) {
        return { ...DEFAULTS };
      }
      const merged = { ...DEFAULTS, ...JSON.parse(raw) } as PrivacySettings;
      merged.blurStrength = Math.min(48, Math.max(28, Number(merged.blurStrength) || 40));
      merged.blurUntilMatch = true;
      merged.revealMode = 'ALWAYS_BLURRED';
      return merged;
    } catch {
      return { ...DEFAULTS };
    }
  }

  private fileToDataUrl(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(String(reader.result || ''));
      reader.onerror = () => reject(reader.error);
      reader.readAsDataURL(file);
    });
  }
}
