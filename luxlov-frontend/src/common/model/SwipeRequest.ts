export interface SwipeRequest {
  targetUserId: string;
  action: 'LIKE' | 'DISLIKE';
} 