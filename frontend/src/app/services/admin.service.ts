import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AdminUserUpdateRequest, RegisterRequest, Role } from '../models/auth.model';
import { RoomType } from '../models/room.model';
import { PaymentStatus, StayStatus } from '../models/reservation.model';
import { AdditionalService, ServicePricingType } from '../models/service.model';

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

export interface AdditionalServiceRequest {
  name: string;
  price: number;
  pricingType: ServicePricingType;
  description?: string;
}

export interface AdminReservationResponse {
  id: number;
  guestName: string;
  guestEmail: string;
  roomId: number;
  roomNumber: string;
  roomType: RoomType;
  checkIn: string;
  checkOut: string;
  guestsCount: number;
  extraServices: string[];
  totalPrice: number;
  depositAmount: number;
  paymentStatus: PaymentStatus;
  stayStatus: StayStatus;
}

export interface AdminReservationUpdateRequest {
  roomId: number;
  checkIn: string;
  checkOut: string;
  guestsCount: number;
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

  createReceptionist(payload: RegisterRequest): Observable<UsersResponse> {
    return this.http.post<UsersResponse>(`${this.apiUrl}/receptionists`, payload);
  }

  updateUser(userId: number, payload: AdminUserUpdateRequest): Observable<UsersResponse> {
    return this.http.put<UsersResponse>(`${this.apiUrl}/users/${userId}`, payload);
  }

  updateUserRole(userId: number, role: Role): Observable<UsersResponse> {
    const params = new HttpParams().set('role', role);
    return this.http.put<UsersResponse>(`${this.apiUrl}/users/${userId}/role`, null, { params });
  }

  deleteUser(userId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/users/${userId}`);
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

  updateRoom(roomId: number, room: RoomRequest): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/rooms/${roomId}`, room);
  }

  getAllServices(): Observable<AdditionalService[]> {
    return this.http.get<AdditionalService[]>(`${this.apiUrl}/services`);
  }

  createService(payload: AdditionalServiceRequest): Observable<AdditionalService> {
    return this.http.post<AdditionalService>(`${this.apiUrl}/services`, payload);
  }

  updateService(serviceId: number, payload: AdditionalServiceRequest): Observable<AdditionalService> {
    return this.http.put<AdditionalService>(`${this.apiUrl}/services/${serviceId}`, payload);
  }

  deleteService(serviceId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/services/${serviceId}`);
  }

  getAllReservations(): Observable<AdminReservationResponse[]> {
    return this.http.get<AdminReservationResponse[]>(`${this.apiUrl}/reservations`);
  }

  updateReservation(reservationId: number, payload: AdminReservationUpdateRequest): Observable<AdminReservationResponse> {
    return this.http.put<AdminReservationResponse>(`${this.apiUrl}/reservations/${reservationId}`, payload);
  }

  cancelReservation(reservationId: number): Observable<AdminReservationResponse> {
    return this.http.put<AdminReservationResponse>(`${this.apiUrl}/reservations/${reservationId}/cancel`, null);
  }

  deleteReservation(reservationId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/reservations/${reservationId}`);
  }
}
