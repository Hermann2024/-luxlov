import { User } from './User';

export interface Match {
  id: number;
  user: User;
  matchedUser: User;
  matchedAt: string;
  status: string;
}
