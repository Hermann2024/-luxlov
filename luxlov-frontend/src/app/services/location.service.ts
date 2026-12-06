import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';

export interface GeoPoint {
  lat: number;
  lng: number;
  source: 'gps' | 'city' | 'default';
  label?: string;
}

const CITY_COORDS: Record<string, { lat: number; lng: number }> = {
  paris: { lat: 48.8566, lng: 2.3522 },
  lyon: { lat: 45.7640, lng: 4.8357 },
  marseille: { lat: 43.2965, lng: 5.3698 },
  bordeaux: { lat: 44.8378, lng: -0.5792 },
  nice: { lat: 43.7102, lng: 7.2620 },
  nantes: { lat: 47.2184, lng: -1.5536 },
  toulouse: { lat: 43.6047, lng: 1.4442 },
  lille: { lat: 50.6292, lng: 3.0573 },
  strasbourg: { lat: 48.5734, lng: 7.7521 },
  rennes: { lat: 48.1173, lng: -1.6778 },
  montpellier: { lat: 43.6108, lng: 3.8767 },
  dijon: { lat: 47.3220, lng: 5.0415 },
  grenoble: { lat: 45.1885, lng: 5.7245 },
  rouen: { lat: 49.4431, lng: 1.0993 },
  cannes: { lat: 43.5528, lng: 7.0174 },
  'aix-en-provence': { lat: 43.5297, lng: 5.4474 },
  'la rochelle': { lat: 46.1603, lng: -1.1511 }
};

@Injectable({ providedIn: 'root' })
export class LocationService {
  private cached: GeoPoint | null = null;

  /** Position viewer : GPS si possible, sinon ville du profil, sinon Paris. */
  resolve(userCity?: string | null): Observable<GeoPoint> {
    if (this.cached) {
      return of(this.cached);
    }

    return new Observable<GeoPoint>((subscriber) => {
      const fallbackCity = this.fromCity(userCity) || {
        lat: 48.8566,
        lng: 2.3522,
        source: 'default' as const,
        label: 'Paris'
      };

      if (typeof navigator === 'undefined' || !navigator.geolocation) {
        this.cached = fallbackCity;
        subscriber.next(fallbackCity);
        subscriber.complete();
        return;
      }

      navigator.geolocation.getCurrentPosition(
        (pos) => {
          this.cached = {
            lat: pos.coords.latitude,
            lng: pos.coords.longitude,
            source: 'gps',
            label: 'GPS'
          };
          try {
            localStorage.setItem('veloura_geo', JSON.stringify(this.cached));
          } catch {
            // ignore
          }
          subscriber.next(this.cached);
          subscriber.complete();
        },
        () => {
          const saved = this.readSaved();
          this.cached = saved || fallbackCity;
          subscriber.next(this.cached);
          subscriber.complete();
        },
        { enableHighAccuracy: false, timeout: 6000, maximumAge: 300000 }
      );
    });
  }

  distanceKm(from: GeoPoint, lat: number, lng: number): number {
    const R = 6371;
    const dLat = this.toRad(lat - from.lat);
    const dLng = this.toRad(lng - from.lng);
    const a =
      Math.sin(dLat / 2) * Math.sin(dLat / 2) +
      Math.cos(this.toRad(from.lat)) * Math.cos(this.toRad(lat)) *
      Math.sin(dLng / 2) * Math.sin(dLng / 2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    return Math.max(1, Math.round(R * c));
  }

  coordsForCity(city?: string | null): { lat: number; lng: number } | null {
    if (!city) {
      return null;
    }
    const key = city.trim().toLowerCase()
      .normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    return CITY_COORDS[key] || null;
  }

  private fromCity(city?: string | null): GeoPoint | null {
    const c = this.coordsForCity(city);
    if (!c) {
      return null;
    }
    return { ...c, source: 'city', label: city || undefined };
  }

  private readSaved(): GeoPoint | null {
    try {
      const raw = localStorage.getItem('veloura_geo');
      if (!raw) {
        return null;
      }
      const parsed = JSON.parse(raw);
      if (typeof parsed?.lat === 'number' && typeof parsed?.lng === 'number') {
        return parsed;
      }
    } catch {
      // ignore
    }
    return null;
  }

  private toRad(v: number): number {
    return (v * Math.PI) / 180;
  }
}
