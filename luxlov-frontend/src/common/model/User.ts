export interface User {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  dateOfBirth: string;
  birthDate?: string;
  gender: string;
  interestedIn: string;
  bio?: string;
  profilePicture?: string;
  photos?: string[];
  city?: string;
  country?: string;
  location?: string;
  occupation?: string;
  education?: string;
  interests?: string[];
  age?: number;
  subscriptionType?: string;
}
