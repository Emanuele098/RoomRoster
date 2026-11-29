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
  currentUserEmail = signal<string | null>(this.getStoredEmail());
  currentUserRole = signal<Role | null>(this.getStoredRole());

  constructor(private http: HttpClient) {}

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
    return localStorage.getItem(this.tokenKey);
  }

  private getStoredRole(): Role | null {
    return localStorage.getItem(this.roleKey) as Role | null;
  }

  private getStoredEmail(): string | null {
    return localStorage.getItem(this.emailKey);
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  isCliente(): boolean {
    return this.currentUserRole() === 'CLIENTE';
  }

  isReceptionist(): boolean {
    return this.currentUserRole() === 'RECEPTIONIST';
  }

  isAdmin(): boolean {
    return this.currentUserRole() === 'AMMINISTRATORE';
  }
}
