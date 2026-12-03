import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { AuthResponse, LoginRequest, RegisterRequest, Role } from '../models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:8080/api/auth';
  private tokenKey = 'roomroster_token';
  private roleKey = 'roomroster_role';
  private emailKey = 'roomroster_email';

  // Signals per reattività istantanea nella UI
  currentUserEmail = signal<string | null>(null);
  currentUserRole = signal<Role | null>(null);

  constructor(private http: HttpClient) {
    this.syncSessionWithToken();
  }

  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/register`, data).pipe(
      tap(res => this.saveSession(res))
    );
  }

  login(data: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, data).pipe(
      tap(res => this.saveSession(res))
    );
  }

  logout(): void {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.roleKey);
    localStorage.removeItem(this.emailKey);
    this.currentUserEmail.set(null);
    this.currentUserRole.set(null);
  }

  private saveSession(res: AuthResponse): void {
    localStorage.setItem(this.tokenKey, res.token);
    localStorage.setItem(this.roleKey, res.role);
    localStorage.setItem(this.emailKey, res.email);
    this.currentUserEmail.set(res.email);
    this.currentUserRole.set(res.role);
  }

  getToken(): string | null {
    const token = localStorage.getItem(this.tokenKey);
    if (!token) {
      return null;
    }

    if (this.isTokenExpired(token)) {
      this.logout();
      return null;
    }

    return token;
  }

  private getStoredRole(): Role | null {
    return localStorage.getItem(this.roleKey) as Role | null;
  }

  private getStoredEmail(): string | null {
    return localStorage.getItem(this.emailKey);
  }

  private syncSessionWithToken(): void {
    const token = localStorage.getItem(this.tokenKey);
    if (!token || this.isTokenExpired(token)) {
      this.logout();
      return;
    }

    this.currentUserEmail.set(this.getStoredEmail());
    this.currentUserRole.set(this.getStoredRole());
  }

  private isTokenExpired(token: string): boolean {
    try {
      const parts = token.split('.');
      if (parts.length !== 3) {
        return true;
      }

      const base64Url = parts[1];
      const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
      const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
      const payload = JSON.parse(atob(padded));

      if (typeof payload.exp !== 'number') {
        return true;
      }

      const nowInSeconds = Math.floor(Date.now() / 1000);
      return payload.exp <= (nowInSeconds + 5);
    } catch {
      return true;
    }
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  isCliente(): boolean {
    return this.isLoggedIn() && this.currentUserRole() === 'CLIENTE';
  }

  isReceptionist(): boolean {
    return this.isLoggedIn() && this.currentUserRole() === 'RECEPTIONIST';
  }

  isAdmin(): boolean {
    return this.isLoggedIn() && this.currentUserRole() === 'AMMINISTRATORE';
  }
}
