import axios from 'axios';
import type { AuthResponse, LoginRequest, Document, DocumentRequest, ShareRequest } from '../types';

const API_BASE_URL = import.meta.env.VITE_API_URL || '/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const authApi = {
  login: async (credentials: LoginRequest): Promise<AuthResponse> => {
    const response = await api.post<AuthResponse>('/auth/login', credentials);
    return response.data;
  },
};

export const documentApi = {
  getAll: async (): Promise<Document[]> => {
    const response = await api.get<Document[]>('/documents');
    return response.data;
  },
  
  getById: async (id: number): Promise<Document> => {
    const response = await api.get<Document>(`/documents/${id}`);
    return response.data;
  },
  
  create: async (data: DocumentRequest): Promise<Document> => {
    const response = await api.post<Document>('/documents', data);
    return response.data;
  },
  
  update: async (id: number, data: DocumentRequest): Promise<Document> => {
    const response = await api.put<Document>(`/documents/${id}`, data);
    return response.data;
  },
  
  delete: async (id: number): Promise<void> => {
    await api.delete(`/documents/${id}`);
  },
  
  upload: async (file: File): Promise<Document> => {
    const formData = new FormData();
    formData.append('file', file);
    
    const response = await api.post<Document>('/documents/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },
  
  share: async (id: number, data: ShareRequest): Promise<void> => {
    await api.post(`/documents/${id}/share`, data);
  },
  
  removeShare: async (documentId: number, userId: number): Promise<void> => {
    await api.delete(`/documents/${documentId}/share/${userId}`);
  },
};

export default api;
