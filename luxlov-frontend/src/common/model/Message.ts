export interface Message {
  id: number;
  matchId: number;
  senderId: number;
  content: string;
  type: 'TEXT' | 'IMAGE' | 'VOICE' | 'LOCATION' | string;
  mediaUrl?: string;
  status: 'SENT' | 'DELIVERED' | 'READ' | string;
  sentAt: string;
  readAt?: string;
  createdAt?: string;
}
