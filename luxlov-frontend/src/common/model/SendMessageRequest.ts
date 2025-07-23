export interface SendMessageRequest {
  receiverId: string;
  content: string;
  messageType: 'TEXT' | 'IMAGE' | 'VOICE';
} 