export type Role = 'CLIENTE' | 'RECEPTIONIST' | 'AMMINISTRATORE';

export interface RegisterRequest {
  name: string;
  surname: string;
  email: string;
  password: string;
}

export interface AdminUserUpdateRequest {
  name: string;
  surname: string;
  email: string;
  password: string;
  role: Role;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  email: string;
  role: Role;
  expiresInMs: number;
}
