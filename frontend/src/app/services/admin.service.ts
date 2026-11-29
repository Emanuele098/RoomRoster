import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Role } from '../models/auth.model';
import { RoomType } from '../models/room.model';

export interface UsersResponse {
  id: number;
  name: string;
  surname: string;
  email: string;
  role: Role;
}

export interface RoomRequest {
  roomNumber: string;
  type: RoomType;
  priceForNight: number;
  maxGuests: number;
  description?: string;
}

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private apiUrl = 'http://localhost:8080/api/admin';

  constructor(private http: HttpClient) {}

  getAllUsers(): Observable<UsersResponse[]> {
    return this.http.get<UsersResponse[]>(`${this.apiUrl}/users`);
  }

  updateUserRole(userId: number, role: Role): Observable<UsersResponse> {
    const params = new HttpParams().set('role', role);
    return this.http.put<UsersResponse>(`${this.apiUrl}/users/${userId}/role`, null, { params });
  }

  getAllRooms(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/rooms`);
  }

  createRoom(room: RoomRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/rooms`, room);
  }

  deleteRoom(roomId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/rooms/${roomId}`);
  }
}
