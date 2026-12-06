import { Component, OnInit, OnDestroy, ViewChild, ElementRef, AfterViewChecked } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ChatService } from '../../services/chat.service';
import { ChatWebsocketService } from '../../services/chat-websocket.service';
import { AuthService } from '../../services/auth.service';
import { PrivacyService } from '../../services/privacy.service';
import { User } from '../../../common/model/User';

@Component({
  selector: 'app-chat',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.css']
})
export class ChatComponent implements OnInit, OnDestroy, AfterViewChecked {
  @ViewChild('messageContainer') private messageContainer!: ElementRef;
  @ViewChild('messageInput') private messageInput!: ElementRef;

  conversations: any[] = [];
  selectedConversation: any = null;
  messages: any[] = [];
  newMessage = '';
  loading = false;
  conversationsLoading = false;
  messagesLoading = false;
  currentUser: User | null = null;
  unreadCounts: { [conversationId: string]: number } = {};

  photoPreview: string | null = null;
  photoFileName = '';
  uploadingPhoto = false;
  revealedPhotoIds = new Set<string>();
  private readonly maxPhotoBytes = 5 * 1024 * 1024;
  private pollTimer: any = null;

  constructor(
    private chatService: ChatService,
    private chatWebSocketService: ChatWebsocketService,
    private authService: AuthService,
    private privacyService: PrivacyService,
    private snackBar: MatSnackBar,
    private route: ActivatedRoute
  ) {}

  get privateChatPhotos(): boolean {
    return this.privacyService.settings.privateChatPhotos;
  }

  get watermark(): string {
    const user = this.currentUser;
    return this.privacyService.watermarkLabel(user?.email, user?.id);
  }

  get blurStrength(): number {
    return this.privacyService.settings.blurStrength;
  }

  ngOnInit(): void {
    this.currentUser = this.authService.getCurrentUser();
    this.loadConversations();
    this.setupWebSocket();
  }

  ngOnDestroy(): void {
    if (this.pollTimer) {
      clearInterval(this.pollTimer);
    }
    this.chatWebSocketService.disconnect();
  }

  ngAfterViewChecked(): void {
    this.scrollToBottom();
  }

  setupWebSocket(): void {
    this.chatWebSocketService.connect().catch(() => undefined);

    this.chatWebSocketService.getMessages().subscribe((message: any) => {
      if (!message) {
        return;
      }
      const selectedMatch = Number(this.selectedConversation?.matchId ?? this.selectedConversation?.id);
      const msgMatch = Number(message.matchId);
      if (this.selectedConversation && msgMatch && msgMatch === selectedMatch) {
        const exists = message.id && this.messages.some((m: any) => m.id === message.id);
        if (!exists) {
          this.messages.push(this.normalizeMessage(message));
          this.scrollToBottom();
        }
      }

      this.updateUnreadCount(message);
    });
  }

  loadConversations(): void {
    this.conversationsLoading = true;
    this.chatService.getConversations().subscribe({
      next: (conversations) => {
        this.conversations = (conversations || []).map((c: any) => this.normalizeConversation(c));
        this.conversationsLoading = false;
        this.loadUnreadCounts();
        const matchId = Number(this.route.snapshot.queryParamMap.get('matchId'));
        const selectedId = Number(this.selectedConversation?.matchId ?? this.selectedConversation?.id);
        if (matchId) {
          this.openMatchConversation(matchId);
        } else if (selectedId) {
          const fresh = this.conversations.find((c: any) => Number(c.matchId) === selectedId);
          if (fresh) {
            this.selectedConversation = fresh;
          }
        }
      },
      error: () => {
        this.snackBar.open('Erreur lors du chargement des conversations', 'Fermer', {
          duration: 3000
        });
        this.conversationsLoading = false;
      }
    });
  }

  private normalizeConversation(c: any): any {
    const other = c.matchedUser || c.otherUser || {};
    const lastRaw = c.lastMessage;
    const lastMessage = typeof lastRaw === 'string'
      ? { content: lastRaw, timestamp: c.lastMessageTime, type: 'TEXT' }
      : (lastRaw || { content: '', timestamp: c.lastMessageTime, type: 'TEXT' });
    return {
      ...c,
      matchId: c.matchId ?? other.id,
      matchedUser: {
        id: other.id,
        firstName: other.firstName || 'Match',
        lastName: other.lastName || '',
        profilePicture: other.profilePicture,
        photos: other.photos || (other.profilePicture ? [other.profilePicture] : []),
        isOnline: other.online ?? other.isOnline ?? true
      },
      lastMessage
    };
  }

  private openMatchConversation(matchId: number): void {
    const existing = this.conversations.find((c: any) => Number(c.matchId) === matchId);
    if (existing) {
      this.selectConversation(existing);
      return;
    }
    const stub = this.normalizeConversation({
      matchId,
      otherUser: { id: matchId, firstName: 'Match', profilePicture: null },
      lastMessage: 'Elle va t’écrire…',
      lastMessageTime: new Date().toISOString(),
      unreadCount: 0
    });
    this.conversations = [stub, ...this.conversations];
    this.selectConversation(stub);
  }

  loadUnreadCounts(): void {
    this.chatService.getUnreadCount().subscribe({
      next: (response: any) => {
        const total = response?.totalUnread ?? response?.unreadCount ?? 0;
        if (this.conversations[0]) {
          const key = this.getConversationKey(this.conversations[0]);
          this.unreadCounts[key] = total;
        }
      },
      error: () => undefined
    });
  }

  selectConversation(conversation: any): void {
    this.selectedConversation = conversation;
    const matchId = Number(conversation.matchId ?? conversation.id);
    this.loadMessages(matchId);
    this.markMessagesAsRead(matchId);
    this.startPolling(matchId);
    try {
      this.chatWebSocketService.subscribeToConversation?.(matchId);
    } catch {
      // optional
    }
  }

  private startPolling(matchId: number): void {
    if (this.pollTimer) {
      clearInterval(this.pollTimer);
    }
    const target = Number(matchId);
    // Relit les messages pour capturer les réponses IA (délai 2–6s)
    this.pollTimer = setInterval(() => {
      const current = Number(this.selectedConversation?.matchId ?? this.selectedConversation?.id);
      if (!this.selectedConversation || current !== target) {
        return;
      }
      this.chatService.getMessages(target).subscribe({
        next: (messages) => {
          const next = (messages || []).map((m: any) => this.normalizeMessage(m));
          if (this.messagesFingerprint(next) !== this.messagesFingerprint(this.messages)) {
            this.messages = next;
            this.scrollToBottom();
          }
        },
        error: () => undefined
      });
    }, 2500);
  }

  private messagesFingerprint(list: any[]): string {
    return (list || []).map((m: any) => `${m.id ?? ''}:${m.senderId ?? ''}:${m.content ?? ''}:${m.sentAt ?? ''}`).join('|');
  }

  loadMessages(matchId: number): void {
    this.messagesLoading = true;
    this.chatService.getMessages(matchId).subscribe({
      next: (messages) => {
        this.messages = (messages || []).map((m: any) => this.normalizeMessage(m));
        this.messagesLoading = false;
        this.scrollToBottom();
      },
      error: () => {
        this.snackBar.open('Erreur lors du chargement des messages', 'Fermer', {
          duration: 3000
        });
        this.messagesLoading = false;
      }
    });
  }

  private normalizeMessage(m: any): any {
    return {
      ...m,
      senderId: m.senderId ?? m.sender?.id,
      matchId: m.matchId ?? m.match?.id,
      sentAt: m.sentAt || m.timestamp
    };
  }

  async onPhotoSelected(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = '';

    if (!file) {
      return;
    }

    if (!file.type.startsWith('image/')) {
      this.snackBar.open('Choisissez une image (JPG, PNG, WEBP…)', 'Fermer', { duration: 3000 });
      return;
    }

    if (file.size > this.maxPhotoBytes) {
      this.snackBar.open('Photo trop lourde (max 5 Mo)', 'Fermer', { duration: 3000 });
      return;
    }

    this.photoFileName = file.name;
    try {
      this.photoPreview = await this.privacyService.stripExif(file);
    } catch {
      const reader = new FileReader();
      reader.onload = () => {
        this.photoPreview = reader.result as string;
      };
      reader.onerror = () => {
        this.snackBar.open('Impossible de lire la photo', 'Fermer', { duration: 3000 });
        this.clearPhoto();
      };
      reader.readAsDataURL(file);
    }
  }

  clearPhoto(): void {
    this.photoPreview = null;
    this.photoFileName = '';
  }

  isImageMessage(message: any): boolean {
    return message?.type === 'IMAGE' || (!!message?.mediaUrl && message?.type !== 'TEXT');
  }

  photoKey(message: any, index: number): string {
    return String(message.id ?? `${message.mediaUrl}-${index}`);
  }

  isPhotoRevealed(message: any, index: number): boolean {
    if (this.isMyMessage(message) || !this.privateChatPhotos) {
      return true;
    }
    return this.revealedPhotoIds.has(this.photoKey(message, index));
  }

  revealPhoto(message: any, index: number): void {
    this.revealedPhotoIds.add(this.photoKey(message, index));
  }

  openImage(url: string, message?: any, index = 0): void {
    if (!url) {
      return;
    }
    if (message && !this.isPhotoRevealed(message, index)) {
      this.revealPhoto(message, index);
      return;
    }
    // Ne pas ouvrir en nouvel onglet : limite les fuites faciles
    this.snackBar.open('Photo protégée — capture d’écran déconseillée', 'OK', { duration: 2200 });
  }

  sendMessage(): void {
    if (!this.selectedConversation) return;
    if (this.uploadingPhoto) return;

    if (this.photoPreview) {
      this.sendPhotoMessage();
      return;
    }

    if (!this.newMessage.trim()) return;

    const matchId = Number(this.selectedConversation.matchId ?? this.selectedConversation.id);
    const content = this.newMessage.trim();
    const messageData = {
      matchId,
      content,
      type: 'TEXT' as const
    };

    // Affichage immédiat, puis resync serveur pour ne pas “perdre” le message
    const optimistic = {
      senderId: Number(this.currentUser?.id),
      content,
      type: 'TEXT',
      status: 'SENT',
      sentAt: new Date().toISOString(),
      _optimistic: true
    };
    this.messages = [...this.messages, optimistic];
    this.newMessage = '';
    this.scrollToBottom();

    this.chatService.sendMessage(messageData).subscribe({
      next: (res) => {
        if (res && res.success === false) {
          this.messages = this.messages.filter((m: any) => m !== optimistic);
          this.snackBar.open(res.message || 'Envoi impossible', 'Fermer', { duration: 3000 });
          return;
        }
        this.loadMessages(matchId);
        this.refreshConversationPreview(matchId, content);
      },
      error: () => {
        this.messages = this.messages.filter((m: any) => m !== optimistic);
        this.snackBar.open('Erreur lors de l\'envoi du message', 'Fermer', {
          duration: 3000
        });
      }
    });
  }

  private sendPhotoMessage(): void {
    if (!this.selectedConversation || !this.photoPreview) return;

    const matchId = Number(this.selectedConversation.matchId ?? this.selectedConversation.id);
    const caption = this.newMessage.trim() || 'Photo';
    const mediaUrl = this.photoPreview;
    const messageData = {
      matchId,
      content: caption,
      type: 'IMAGE' as const,
      mediaUrl
    };

    this.uploadingPhoto = true;
    const optimistic = {
      senderId: Number(this.currentUser?.id),
      content: caption,
      type: 'IMAGE',
      mediaUrl,
      status: 'SENT',
      sentAt: new Date().toISOString(),
      _optimistic: true
    };
    this.messages = [...this.messages, optimistic];
    this.newMessage = '';
    this.clearPhoto();
    this.scrollToBottom();

    this.chatService.sendMessage(messageData).subscribe({
      next: (res) => {
        this.uploadingPhoto = false;
        if (res && res.success === false) {
          this.messages = this.messages.filter((m: any) => m !== optimistic);
          this.snackBar.open(res.message || 'Envoi impossible', 'Fermer', { duration: 3000 });
          return;
        }
        this.loadMessages(matchId);
        this.refreshConversationPreview(matchId, '📷 Photo');
      },
      error: () => {
        this.uploadingPhoto = false;
        this.snackBar.open('Photo visible localement — envoi serveur échoué', 'Fermer', { duration: 2500 });
      }
    });
  }

  private refreshConversationPreview(matchId: number, content: string): void {
    const conv = this.conversations.find((c: any) => Number(c.matchId) === Number(matchId));
    if (conv) {
      conv.lastMessage = { content, timestamp: new Date().toISOString(), type: 'TEXT' };
    }
  }

  markMessagesAsRead(matchId: number): void {
    const key = String(matchId);
    this.unreadCounts[key] = 0;
  }

  updateUnreadCount(message: any): void {
    if (message.senderId !== this.currentUser?.id) {
      const key = String(message.matchId ?? message.senderId);
      this.unreadCounts[key] = (this.unreadCounts[key] || 0) + 1;
    }
  }

  private getConversationKey(conversation: any): string {
    return String(conversation.matchId ?? conversation.id ?? conversation.matchedUser?.id ?? '');
  }

  scrollToBottom(): void {
    try {
      if (this.messageContainer) {
        this.messageContainer.nativeElement.scrollTop = this.messageContainer.nativeElement.scrollHeight;
      }
    } catch (err) {
      console.error('Erreur lors du scroll:', err);
    }
  }

  onKeyPress(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }

  isMyMessage(message: any): boolean {
    const sid = Number(message.senderId ?? message.sender?.id);
    const me = Number(this.currentUser?.id);
    return Number.isFinite(sid) && Number.isFinite(me) && sid === me;
  }

  getProfileImage(user: any): string {
    if (user?.photos?.length) {
      return user.photos[0];
    }
    return user?.profilePicture || 'assets/default-profile.jpg';
  }

  formatMessageTime(timestamp: string): string {
    const date = new Date(timestamp);
    const now = new Date();
    const diffInHours = (now.getTime() - date.getTime()) / (1000 * 60 * 60);

    if (diffInHours < 24) {
      return date.toLocaleTimeString('fr-FR', { 
        hour: '2-digit', 
        minute: '2-digit' 
      });
    } else if (diffInHours < 48) {
      return 'Hier';
    } else {
      return date.toLocaleDateString('fr-FR', { 
        day: '2-digit', 
        month: '2-digit' 
      });
    }
  }

  getUnreadCount(userId: string): number {
    return this.unreadCounts[userId] || 0;
  }

  hasUnreadMessages(userId: string): boolean {
    return this.getUnreadCount(userId) > 0;
  }
} 