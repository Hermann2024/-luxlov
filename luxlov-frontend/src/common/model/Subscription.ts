export interface Subscription {
  id: number;
  userId: number;
  planId: string;
  planName: string;
  price: number;
  currency?: string;
  status: 'ACTIVE' | 'EXPIRED' | 'CANCELLED' | 'PENDING' | string;
  paymentMethod: string;
  startDate: string;
  expiryDate: string;
  createdAt?: string;
}
