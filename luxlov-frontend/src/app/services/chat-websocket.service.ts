import { Injectable } from '@angular/core';
import { Client, IMessage, Stomp } from '@stomp/stompjs';
import * as SockJS from 'sockjs-client';
import { BehaviorSubject, Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { environment } from '../../environments/environment';

export interface ChatMessage {
  matchId: number;
  content: string;
  type: 'TEXT' | 'IMAGE' | 'VOICE' | 'LOCATION';
  mediaUrl?: string;
  senderId?: number;
  timestamp?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ChatWebsocketService {
  private stompClient: Client | null = null;
  private connectionStatus = new BehaviorSubject<boolean>(false);
  private messageSubject = new BehaviorSubject<ChatMessage | null>(null);

  constructor(private authService: AuthService) {}

  connect(): Promise<void> {
    return new Promise((resolve, reject) => {
      const token = this.authService.token;
      if (!token) {
        reject('Token non disponible');
        return;
      }

      this.stompClient = new Client({
        brokerURL: undefined,
        webSocketFactory: () => new (SockJS as any)(environment.websocketUrl),
        connectHeaders: { Authorization: token },
        debug: (str) => console.log('WebSocket Debug:', str),
        reconnectDelay: 5000,
        heartbeatIncoming: 4000,
        heartbeatOutgoing: 4000,
      });

      this.stompClient.onConnect = () => {
        console.log('WebSocket connecté');
        this.connectionStatus.next(true);
        resolve();
      };

      this.stompClient.onStompError = (frame) => {
        console.error('Erreur WebSocket:', frame);
        this.connectionStatus.next(false);
        reject(frame);
      };

      this.stompClient.onDisconnect = () => {
        console.log('WebSocket déconnecté');
        this.connectionStatus.next(false);
      };

      this.stompClient.activate();
    });
  }

  subscribeToConversation(matchId: number): void {
    if (!this.stompClient || !this.stompClient.connected) {
      console.error('WebSocket non connecté');
      return;
    }

    this.stompClient.subscribe(
      `/topic/conversation.${matchId}`,
      (message: IMessage) => {
        try {
          const chatMessage: ChatMessage = JSON.parse(message.body);
          this.messageSubject.next(chatMessage);
        } catch (error) {
          console.error('Erreur parsing message:', error);
        }
      }
    );
  }

  sendMessage(matchId: number, content: string, type: 'TEXT' | 'IMAGE' | 'VOICE' | 'LOCATION' = 'TEXT', mediaUrl?: string): void {
    if (!this.stompClient || !this.stompClient.connected) {
      console.error('WebSocket non connecté');
      return;
    }

    const message = {
      matchId,
      content,
      type,
      mediaUrl
    };

    this.stompClient.publish({
      destination: '/app/chat.sendMessage',
      body: JSON.stringify(message),
    });
  }

  disconnect(): void {
    if (this.stompClient) {
      this.stompClient.deactivate();
      this.stompClient = null;
      this.connectionStatus.next(false);
    }
  }

  // Observables pour écouter les changements
  getConnectionStatus(): Observable<boolean> {
    return this.connectionStatus.asObservable();
  }

  getMessages(): Observable<ChatMessage | null> {
    return this.messageSubject.asObservable();
  }

  // Méthode pour nettoyer les messages
  clearMessages(): void {
    this.messageSubject.next(null);
  }

  // Méthode pour vérifier si connecté
  isConnected(): boolean {
    return this.stompClient?.connected || false;
  }

  // Méthode pour se reconnecter
  reconnect(): Promise<void> {
    this.disconnect();
    return this.connect();
  }
} 