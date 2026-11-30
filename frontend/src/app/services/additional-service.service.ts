import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AdditionalService } from '../models/service.model';

@Injectable({
  providedIn: 'root'
})
export class AdditionalServiceService {
  private apiUrl = 'http://localhost:8080/api/services';

  constructor(private http: HttpClient) {}

  getAllServices(): Observable<AdditionalService[]> {
    return this.http.get<AdditionalService[]>(this.apiUrl);
  }
}
