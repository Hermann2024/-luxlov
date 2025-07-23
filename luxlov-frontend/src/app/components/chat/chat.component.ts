import { Component, OnInit, OnDestroy, ViewChild, ElementRef, AfterViewChecked } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ChatService } from '../../services/chat.service';
import { ChatWebSocketService } from '../../services/chat-websocket.service';
import { AuthService } from '../../services/auth.service';
import { User } from '../../../common/model/User';
import { Message } from '../../../common/model/Message';
import { ConversationResponse } from '../../../common/model/ConversationResponse';

@Component({
  selector: 'app-chat',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.css']
})
export class ChatComponent implements OnInit, OnDestroy, AfterViewChecked {
  @ViewChild('messageContainer') private messageContainer!: ElementRef;
  @ViewChild('messageInput') private messageInput!: ElementRef;

  conversations: ConversationResponse[] = [];
  selectedConversation: ConversationResponse | null = null;
  messages: Message[] = [];
  newMessage = '';
  loading = false;
  conversationsLoading = false;
  messagesLoading = false;
  currentUser: User | null = null;
  unreadCounts: { [conversationId: string]: number } = {};

  constructor(
    private chatService: ChatService,
    private chatWebSocketService: ChatWebSocketService,
    private authService: AuthService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.currentUser = this.authService.getCurrentUser();
    this.loadConversations();
    this.setupWebSocket();
  }

  ngOnDestroy(): void {
    this.chatWebSocketService.disconnect();
  }

  ngAfterViewChecked(): void {
    this.scrollToBottom();
  }

  setupWebSocket(): void {
    this.chatWebSocketService.connect();
    
    this.chatWebSocketService.onMessageReceived().subscribe((message: Message) => {
      if (this.selectedConversation && 
          (message.senderId === this.selectedConversation.matchedUser.id || 
           message.receiverId === this.selectedConversation.matchedUser.id)) {
        this.messages.push(message);
        this.scrollToBottom();
      }
      
      // Update unread count
      this.updateUnreadCount(message);
    });

    this.chatWebSocketService.onConnectionStatus().subscribe((connected: boolean) => {
      if (!connected) {
        this.snackBar.open('Connexion perdue. Tentative de reconnexion...', 'Fermer', {
          duration: 3000
        });
      }
    });
  }

  loadConversations(): void {
    this.conversationsLoading = true;
    this.chatService.getConversations().subscribe({
      next: (conversations) => {
        this.conversations = conversations;
        this.conversationsLoading = false;
        
        // Load unread counts for each conversation
        this.loadUnreadCounts();
      },
      error: (error) => {
        console.error('Erreur lors du chargement des conversations:', error);
        this.snackBar.open('Erreur lors du chargement des conversations', 'Fermer', {
          duration: 3000
        });
        this.conversationsLoading = false;
      }
    });
  }

  loadUnreadCounts(): void {
    this.conversations.forEach(conversation => {
      this.chatService.getUnreadCount(conversation.matchedUser.id).subscribe({
        next: (response) => {
          this.unreadCounts[conversation.matchedUser.id] = response.unreadCount;
        },
        error: (error) => {
          console.error('Erreur lors du chargement du nombre de messages non lus:', error);
        }
      });
    });
  }

  selectConversation(conversation: ConversationResponse): void {
    this.selectedConversation = conversation;
    this.loadMessages(conversation.matchedUser.id);
    this.markMessagesAsRead(conversation.matchedUser.id);
  }

  loadMessages(userId: string): void {
    this.messagesLoading = true;
    this.chatService.getMessages(userId).subscribe({
      next: (messages) => {
        this.messages = messages;
        this.messagesLoading = false;
        this.scrollToBottom();
      },
      error: (error) => {
        console.error('Erreur lors du chargement des messages:', error);
        this.snackBar.open('Erreur lors du chargement des messages', 'Fermer', {
          duration: 3000
        });
        this.messagesLoading = false;
      }
    });
  }

  sendMessage(): void {
    if (!this.newMessage.trim() || !this.selectedConversation) return;

    const messageData = {
      receiverId: this.selectedConversation.matchedUser.id,
      content: this.newMessage.trim(),
      messageType: 'TEXT'
    };

    this.chatService.sendMessage(messageData).subscribe({
      next: (message) => {
        this.messages.push(message);
        this.newMessage = '';
        this.scrollToBottom();
        
        // Send via WebSocket for real-time delivery
        this.chatWebSocketService.sendMessage(message);
      },
      error: (error) => {
        console.error('Erreur lors de l\'envoi du message:', error);
        this.snackBar.open('Erreur lors de l\'envoi du message', 'Fermer', {
          duration: 3000
        });
      }
    });
  }

  markMessagesAsRead(userId: string): void {
    this.chatService.markMessagesAsRead(userId).subscribe({
      next: () => {
        this.unreadCounts[userId] = 0;
      },
      error: (error) => {
        console.error('Erreur lors du marquage des messages comme lus:', error);
      }
    });
  }

  updateUnreadCount(message: Message): void {
    if (message.senderId !== this.currentUser?.id) {
      const conversation = this.conversations.find(c => 
        c.matchedUser.id === message.senderId || c.matchedUser.id === message.receiverId
      );
      
      if (conversation) {
        const userId = message.senderId === this.currentUser?.id ? message.receiverId : message.senderId;
        if (this.unreadCounts[userId]) {
          this.unreadCounts[userId]++;
        } else {
          this.unreadCounts[userId] = 1;
        }
      }
    }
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

  getProfileImage(user: User): string {
    if (user.photos && user.photos.length > 0) {
      return user.photos[0];
    }
    return 'assets/default-profile.jpg';
  }

  isMyMessage(message: Message): boolean {
    return message.senderId === this.currentUser?.id;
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