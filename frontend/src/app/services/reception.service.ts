import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CheckOutResponse, ReservationResponse } from '../models/reservation.model';
import { CleaningStatus, RoomResponse } from '../models/room.model';

@Injectable({
  providedIn: 'root'
})
export class ReceptionService {
  private apiUrl = 'http://localhost:8080/api/reception';

  constructor(private http: HttpClient) {}

  getArrivals(date?: string): Observable<ReservationResponse[]> {
    let params = new HttpParams();
    if (date) {
      params = params.set('date', date);
    }
    return this.http.get<ReservationResponse[]>(`${this.apiUrl}/arrivals`, { params });
  }

  getInHouseGuests(): Observable<ReservationResponse[]> {
    return this.http.get<ReservationResponse[]>(`${this.apiUrl}/in-house`);
  }

  getDepartures(date?: string): Observable<ReservationResponse[]> {
    let params = new HttpParams();
    if (date) {
      params = params.set('date', date);
    }
    return this.http.get<ReservationResponse[]>(`${this.apiUrl}/departures`, { params });
  }

  lookupByCode(code: string): Observable<ReservationResponse> {
    const params = new HttpParams().set('code', code);
    return this.http.get<ReservationResponse>(`${this.apiUrl}/lookup`, { params });
  }

  checkIn(reservationId: number): Observable<ReservationResponse> {
    return this.http.post<ReservationResponse>(`${this.apiUrl}/check-in/${reservationId}`, {});
  }

  checkOut(reservationId: number): Observable<CheckOutResponse> {
    return this.http.post<CheckOutResponse>(`${this.apiUrl}/check-out/${reservationId}`, {});
  }

  settleBalance(reservationId: number): Observable<ReservationResponse> {
    return this.http.post<ReservationResponse>(`${this.apiUrl}/settle-balance/${reservationId}`, {});
  }

  updateCleaningStatus(roomId: number, status: CleaningStatus): Observable<RoomResponse> {
    const params = new HttpParams().set('status', status);
    return this.http.put<RoomResponse>(`${this.apiUrl}/rooms/${roomId}/cleaning-status`, {}, { params });
  }

  getAllRooms(): Observable<RoomResponse[]> {
    return this.http.get<RoomResponse[]>(`${this.apiUrl}/rooms`);
  }
}
