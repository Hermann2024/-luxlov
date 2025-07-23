export interface SwipeResponse {
  isMatch: boolean;
  matchedUser?: {
    id: string;
    firstName: string;
    lastName: string;
    photos?: string[];
  };
  message: string;
} 