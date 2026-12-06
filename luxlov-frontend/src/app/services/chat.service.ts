import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { environment } from '../../environments/environment';

export interface Message {
  id: number;
  matchId: number;
  senderId: number;
  content: string;
  type: 'TEXT' | 'IMAGE' | 'VOICE' | 'LOCATION';
  mediaUrl?: string;
  status: 'SENT' | 'DELIVERED' | 'READ';
  sentAt: string;
  readAt?: string;
}

export interface SendMessageRequest {
  matchId: number;
  content: string;
  type: 'TEXT' | 'IMAGE' | 'VOICE' | 'LOCATION';
  mediaUrl?: string;
}

export interface Conversation {
  matchId: number;
  otherUser: {
    id: number;
    firstName: string;
    lastName: string;
    profilePicture?: string;
  };
  lastMessage: string;
  lastMessageTime: string;
  unreadCount: number;
  status: string;
}

export interface MessageResponse {
  success: boolean;
  message: string;
}

export interface UnreadCountResponse {
  totalUnread: number;
  unreadByMatchId: number;
}

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private apiUrl = environment.messagingServiceUrl;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) { }

  bootstrapMatch(payload: {
    profileId: number;
    firstName?: string;
    occupation?: string;
    city?: string;
    bio?: string;
    interests?: string[];
    profilePicture?: string;
  }): Observable<MessageResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<MessageResponse>(`${this.apiUrl}/bootstrap-match`, payload, { headers });
  }

  sendMessage(messageRequest: SendMessageRequest): Observable<MessageResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<MessageResponse>(`${this.apiUrl}/send`, messageRequest, { headers });
  }

  getConversations(): Observable<Conversation[]> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<Conversation[]>(`${this.apiUrl}/conversations`, { headers });
  }

  getMessages(matchId: number, lastMessageId?: number): Observable<Message[]> {
    const headers = this.authService.getAuthHeaders();
    let url = `${this.apiUrl}/messages/${matchId}`;
    if (lastMessageId) {
      url += `?lastMessageId=${lastMessageId}`;
    }
    return this.http.get<Message[]>(url, { headers });
  }

  markAsRead(messageId: number): Observable<MessageResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.put<MessageResponse>(`${this.apiUrl}/messages/${messageId}/read`, {}, { headers });
  }

  getUnreadCount(): Observable<UnreadCountResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<UnreadCountResponse>(`${this.apiUrl}/unread-count`, { headers });
  }

  // Méthodes utilitaires
  formatMessageTime(dateString: string): string {
    const date = new Date(dateString);
    const now = new Date();
    const diffInHours = (now.getTime() - date.getTime()) / (1000 * 60 * 60);

    if (diffInHours < 1) {
      return 'À l\'instant';
    } else if (diffInHours < 24) {
      return `${Math.floor(diffInHours)}h`;
    } else if (diffInHours < 168) { // 7 jours
      return `${Math.floor(diffInHours / 24)}j`;
    } else {
      return date.toLocaleDateString('fr-FR');
    }
  }

  isMessageFromCurrentUser(message: Message): boolean {
    const currentUser = this.authService.currentUserValue;
    return currentUser ? message.senderId === currentUser.id : false;
  }

  getOtherUserName(conversation: Conversation): string {
    return `${conversation.otherUser.firstName} ${conversation.otherUser.lastName}`;
  }

  getOtherUserPicture(conversation: Conversation): string {
    return conversation.otherUser.profilePicture || 'assets/images/default-profile.jpg';
  }
} 