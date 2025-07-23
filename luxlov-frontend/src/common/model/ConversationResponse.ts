import { User } from './User';
import { Message } from './Message';

export interface ConversationResponse {
  id: string;
  matchedUser: User;
  lastMessage?: Message;
  unreadCount: number;
  createdAt: string;
  updatedAt: string;
} 