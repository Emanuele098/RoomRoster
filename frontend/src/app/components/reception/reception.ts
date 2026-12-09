import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ReceptionService } from '../../services/reception.service';
import { CheckOutResponse, ReservationResponse } from '../../models/reservation.model';
import { CleaningStatus, RoomResponse } from '../../models/room.model';

@Component({
  selector: 'app-reception',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './reception.html',
  styleUrl: './reception.css'
})
export class ReceptionComponent implements OnInit {
  private receptionService = inject(ReceptionService);
  private cdr = inject(ChangeDetectorRef);
  private route = inject(ActivatedRoute);

  activeTab: 'arrivals' | 'inHouse' | 'departures' | 'rooms' = 'arrivals';

  // Corrispondenza tra segmento di URL e scheda
  private readonly tabFromUrl: Record<string, 'arrivals' | 'inHouse' | 'departures' | 'rooms'> = {
    checkin: 'arrivals',
    ospiti: 'inHouse',
    checkout: 'departures',
    pulizie: 'rooms'
  };

  // Ricerca rapida QR Code
  qrSearchCode: string = '';
  searchedReservation?: ReservationResponse;

  // Ultimo check-in effettuato (per permettere saldo immediato al banco)
  lastCheckedIn?: ReservationResponse;

  arrivals: ReservationResponse[] = [];
  inHouseGuests: ReservationResponse[] = [];
  departures: ReservationResponse[] = [];
  rooms: RoomResponse[] = [];

  isLoading = false;
  successMessage = '';
  errorMessage = '';

  lastCheckOut?: CheckOutResponse;

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      this.activeTab = this.tabFromUrl[params.get('tab') ?? ''] ?? 'arrivals';
      this.cdr.detectChanges();
    });
    this.loadAllData();
  }

  loadAllData(): void {
    this.loadArrivals();
    this.loadInHouseGuests();
    this.loadDepartures();
    this.loadRooms();
  }

  loadArrivals(): void {
    this.receptionService.getArrivals().subscribe({
      next: (data) => {
        this.arrivals = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Errore nel caricamento degli arrivi';
        this.cdr.detectChanges();
      }
    });
  }

  loadInHouseGuests(): void {
    this.receptionService.getInHouseGuests().subscribe({
      next: (data) => {
        this.inHouseGuests = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Errore nel caricamento degli ospiti in struttura';
        this.cdr.detectChanges();
      }
    });
  }

  loadDepartures(): void {
    this.receptionService.getDepartures().subscribe({
      next: (data) => {
        this.departures = data;
        this.cdr.detectChanges();
      },
      error: () => {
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
      error: () => {
        this.errorMessage = 'Errore nel caricamento delle camere';
        this.cdr.detectChanges();
      }
    });
  }

  searchByQrCode(): void {
    if (!this.qrSearchCode.trim()) return;
    this.clearMessages();
    this.receptionService.lookupByCode(this.qrSearchCode).subscribe({
      next: (res) => {
        this.searchedReservation = res;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.searchedReservation = undefined;
        this.errorMessage = err.error?.message || 'Prenotazione non trovata per il codice inserito.';
        this.cdr.detectChanges();
      }
    });
  }

  clearQrSearch(): void {
    this.qrSearchCode = '';
    this.searchedReservation = undefined;
    this.cdr.detectChanges();
  }

  performCheckIn(reservationId: number): void {
    this.clearMessages();
    this.receptionService.checkIn(reservationId).subscribe({
      next: (res) => {
        this.successMessage = `Check-in completato con successo per Camera ${res.roomNumber}!`;
        if (res.paymentStatus !== 'SALDATO') {
          this.lastCheckedIn = res;
        }
        if (this.searchedReservation?.id === res.id) {
          this.searchedReservation = res;
        }
        this.loadAllData();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile effettuare il check-in. Verifica lo stato della camera.';
        this.cdr.detectChanges();
      }
    });
  }

  performCheckOut(reservationId: number): void {
    this.clearMessages();
    this.receptionService.checkOut(reservationId).subscribe({
      next: (res) => {
        this.lastCheckOut = res;
        this.successMessage = `Check-out effettuato per Camera ${res.roomNumber}. Camera impostata a DA PULIRE.`;
        if (this.searchedReservation?.id === res.reservationId) {
          this.searchedReservation = { ...this.searchedReservation, stayStatus: res.stayStatus, paymentStatus: res.paymentStatus };
        }
        this.loadAllData();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile effettuare il check-out.';
        this.cdr.detectChanges();
      }
    });
  }

  registerBalancePaid(reservationId: number): void {
    if (!confirm('Confermi di aver incassato in hotel il saldo rimanente della prenotazione?')) {
      return;
    }

    this.clearMessages();
    this.receptionService.settleBalance(reservationId).subscribe({
      next: (updated) => {
        this.successMessage = `Saldo finale registrato con successo per la prenotazione #${updated.id} (Camera ${updated.roomNumber})!`;
        if (this.searchedReservation?.id === updated.id) {
          this.searchedReservation = updated;
        }
        if (this.lastCheckedIn?.id === updated.id) {
          this.lastCheckedIn = undefined;
        }
        if (this.lastCheckOut?.reservationId === updated.id) {
          this.lastCheckOut = {
            ...this.lastCheckOut,
            remainingBalance: 0,
            paymentStatus: updated.paymentStatus
          };
        }
        this.loadAllData();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile registrare il saldo.';
        this.cdr.detectChanges();
      }
    });
  }

  changeCleaningStatus(roomId: number, newStatus: CleaningStatus): void {
    this.clearMessages();
    this.receptionService.updateCleaningStatus(roomId, newStatus).subscribe({
      next: (room) => {
        this.successMessage = `Camera ${room.roomNumber || roomId} aggiornata a: ${newStatus}`;
        this.loadRooms();
      },
      error: () => {
        this.errorMessage = 'Errore nell\'aggiornamento dello stato pulizia.';
        this.cdr.detectChanges();
      }
    });
  }

  getRemainingAmount(res: ReservationResponse): number {
    if (res.paymentStatus === 'SALDATO') return 0;
    return Math.round((res.totalPrice - res.depositAmount) * 100) / 100;
  }

  private clearMessages(): void {
    this.successMessage = '';
    this.errorMessage = '';
    this.lastCheckOut = undefined;
    this.lastCheckedIn = undefined;
  }

  getCleaningBadgeClass(status?: CleaningStatus): string {
    switch (status) {
      case 'PULITA': return 'badge-success';
      case 'IN_PULIZIA': return 'badge-warning';
      case 'DA_PULIRE': return 'badge-danger';
      default: return 'badge-secondary';
    }
  }

  isRoomOccupied(room: RoomResponse): boolean {
      return Boolean(room.roomNumber && this.inHouseGuests.some(guest => guest.roomNumber === room.roomNumber));
    }
}
