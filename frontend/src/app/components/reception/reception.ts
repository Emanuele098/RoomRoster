import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReceptionService } from '../../services/reception.service';
import { CheckOutResponse, ReservationResponse } from '../../models/reservation.model';
import { CleaningStatus, RoomResponse } from '../../models/room.model';

@Component({
  selector: 'app-reception',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reception.html',
  styleUrl: './reception.css'
})
export class ReceptionComponent implements OnInit {
  private receptionService = inject(ReceptionService);
  private cdr = inject(ChangeDetectorRef);

  activeTab: 'arrivals' | 'departures' | 'rooms' = 'arrivals';
  selectedDate: string = '';

  arrivals: ReservationResponse[] = [];
  departures: ReservationResponse[] = [];
  rooms: RoomResponse[] = [];

  isLoading = false;
  successMessage = '';
  errorMessage = '';

  // Dati dell'ultimo checkout completato
  lastCheckOut?: CheckOutResponse;

  ngOnInit(): void {
    this.selectedDate = new Date().toISOString().split('T')[0];
    this.loadAllData();
  }

  loadAllData(): void {
    this.loadArrivals();
    this.loadDepartures();
    this.loadRooms();
  }

  loadArrivals(): void {
    this.receptionService.getArrivals(this.selectedDate).subscribe({
      next: (data) => {
        this.arrivals = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = 'Errore nel caricamento degli arrivi';
        this.cdr.detectChanges();
      }
    });
  }

  loadDepartures(): void {
    this.receptionService.getDepartures(this.selectedDate).subscribe({
      next: (data) => {
        this.departures = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = 'Errore nel caricamento delle partenze';
        this.cdr.detectChanges();
      }
    });
  }

  loadRooms(): void {
    this.receptionService.getAllRooms().subscribe({
      next: (data) => {
        this.rooms = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = 'Errore nel caricamento delle camere';
        this.cdr.detectChanges();
      }
    });
  }

  onDateChange(): void {
    this.loadArrivals();
    this.loadDepartures();
  }

  performCheckIn(reservationId: number): void {
    this.clearMessages();
    this.receptionService.checkIn(reservationId).subscribe({
      next: (res) => {
        this.successMessage = `Check-in completato con successo per Camera ${res.roomNumber}!`;
        this.loadAllData();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile effettuare il check-in. Verifica lo stato della camera.';
      }
    });
  }

  performCheckOut(reservationId: number): void {
    this.clearMessages();
    this.receptionService.checkOut(reservationId).subscribe({
      next: (res) => {
        this.lastCheckOut = res;
        this.successMessage = `Check-out effettuato per Camera ${res.roomNumber}. Camera impostata a DA PULIRE.`;
        this.loadAllData();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile effettuare il check-out.';
      }
    });
  }

  changeCleaningStatus(roomId: number, newStatus: CleaningStatus): void {
    this.clearMessages();
    this.receptionService.updateCleaningStatus(roomId, newStatus).subscribe({
      next: (room) => {
        this.successMessage = `Camera ${room.number || roomId} aggiornata a: ${newStatus}`;
        this.loadRooms();
      },
      error: (err) => {
        this.errorMessage = 'Errore nell\'aggiornamento dello stato pulizia.';
      }
    });
  }

  private clearMessages(): void {
    this.successMessage = '';
    this.errorMessage = '';
    this.lastCheckOut = undefined;
  }

  getCleaningBadgeClass(status?: CleaningStatus): string {
    switch (status) {
      case 'PULITA': return 'badge-success';
      case 'IN_PULIZIA': return 'badge-warning';
      case 'DA_PULIRE': return 'badge-danger';
      default: return 'badge-secondary';
    }
  }
}
