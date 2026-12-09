export interface User {
  id: number;
  email: string;
  name: string;
}

export interface AuthResponse {
  token: string;
  type: string;
  userId: number;
  email: string;
  name: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface Document {
  id: number;
  title: string;
  content: string;
  ownerId: number;
  ownerName: string;
  ownerEmail: string;
  isOwner: boolean;
  createdAt: string;
  updatedAt: string;
  shares: ShareInfo[];
}

export interface ShareInfo {
  userId: number;
  userEmail: string;
  userName: string;
  permission: 'READ' | 'WRITE';
}

export interface DocumentRequest {
  title: string;
  content: string;
}

export interface ShareRequest {
  userEmail: string;
  permission: 'READ' | 'WRITE';
}
