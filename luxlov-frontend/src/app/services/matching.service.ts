import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

export interface Profile {
  id: number;
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  gender: string;
  bio?: string;
  profilePicture?: string;
  city?: string;
  country?: string;
  age?: number;
}

export interface SwipeRequest {
  targetUserId: number;
  swipeType: 'LIKE' | 'DISLIKE' | 'SUPER_LIKE';
}

export interface SwipeResponse {
  isMatch: boolean;
  matchedUser?: Profile;
  message: string;
  success: boolean;
}

export interface Match {
  id: number;
  user1: Profile;
  user2: Profile;
  status: string;
  matchedAt: string;
  lastInteractionAt: string;
}

export interface MatchingStats {
  totalLikes: number;
  totalDislikes: number;
  totalMatches: number;
  totalSuperLikes: number;
  remainingSuperLikes: number;
}

@Injectable({
  providedIn: 'root'
})
export class MatchingService {
  private apiUrl = 'http://localhost:8082/api/matching';

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) { }

  getProfiles(page: number = 0, size: number = 10): Observable<Profile[]> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<Profile[]>(`${this.apiUrl}/profiles?page=${page}&size=${size}`, { headers });
  }

  swipe(swipeRequest: SwipeRequest): Observable<SwipeResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<SwipeResponse>(`${this.apiUrl}/swipe`, swipeRequest, { headers });
  }

  getMatches(): Observable<Match[]> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<Match[]>(`${this.apiUrl}/matches`, { headers });
  }

  unmatch(targetUserId: number): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post(`${this.apiUrl}/unmatch`, { targetUserId }, { headers });
  }

  getStats(): Observable<MatchingStats> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<MatchingStats>(`${this.apiUrl}/stats`, { headers });
  }

  // Méthode utilitaire pour calculer l'âge
  calculateAge(dateOfBirth: string): number {
    const today = new Date();
    const birthDate = new Date(dateOfBirth);
    let age = today.getFullYear() - birthDate.getFullYear();
    const monthDiff = today.getMonth() - birthDate.getMonth();
    
    if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
      age--;
    }
    
    return age;
  }

  // Méthode pour formater le nom complet
  getFullName(profile: Profile): string {
    return `${profile.firstName} ${profile.lastName}`;
  }

  // Méthode pour obtenir la photo de profil ou une image par défaut
  getProfilePicture(profile: Profile): string {
    return profile.profilePicture || 'assets/images/default-profile.jpg';
  }
} 