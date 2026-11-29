import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { RoomResponse, RoomType } from '../models/room.model';

@Injectable({
  providedIn: 'root'
})
export class RoomService {
  private apiUrl = 'http://localhost:8080/api/rooms';

  constructor(private http: HttpClient) {}

  findAvailableRooms(checkIn: string, checkOut: string, guests: number, type?: RoomType): Observable<RoomResponse[]> {
    let params = new HttpParams()
      .set('checkIn', checkIn)
      .set('checkOut', checkOut)
      .set('guests', guests.toString());

    if (type) {
      params = params.set('type', type);
    }

    return this.http.get<RoomResponse[]>(`${this.apiUrl}/available`, { params });
  }
}
