export interface AuthUser {
  id: number;
  email: string;
  fullName: string;
  roles: string[];
}

export interface AuthEnvelope<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}
