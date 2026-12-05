import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ReservationService } from '../../services/reservation.service';
import { ReservationResponse } from '../../models/reservation.model';

@Component({
  selector: 'app-my-reservations',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './my-reservations.html',
  styleUrl: './my-reservations.css'
})
export class MyReservationsComponent implements OnInit {
  private reservationService = inject(ReservationService);
  private cdr = inject(ChangeDetectorRef);

  reservations: ReservationResponse[] = [];
  isLoading = true;
  errorMessage = '';
  successMessage = '';

  ngOnInit(): void {
    this.loadReservations();
  }

  loadReservations(): void {
    this.isLoading = true;
    this.cdr.detectChanges();
    this.reservationService.getMyReservations().subscribe({
      next: (data) => {
        this.reservations = data;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = 'Errore nel caricamento delle prenotazioni';
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  cancelReservation(id: number): void {
    if (confirm('Sei sicuro di voler annullare questa prenotazione?')) {
      this.reservationService.cancelReservation(id).subscribe({
        next: () => {
          this.successMessage = 'Prenotazione annullata con successo!';
          this.loadReservations();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Impossibile annullare la prenotazione.';
        }
      });
    }
  }

  payRemaining(id: number): void {
    this.reservationService.checkout(id).subscribe({
      next: (res) => {
        window.location.href = res.checkoutUrl;
      },
      error: (err) => {
        this.errorMessage = 'Errore nell\'avvio del pagamento.';
      }
    });
  }

  getStayBadgeClass(status: string): string {
    switch (status) {
      case 'CONFERMATA': return 'badge-info';
      case 'CHECKED_IN': return 'badge-success';
      case 'CHECKED_OUT': return 'badge-secondary';
      case 'CANCELLATA': return 'badge-danger';
      default: return 'badge-secondary';
    }
  }

  getPaymentBadgeClass(status: string): string {
      switch (status) {
        case 'PAGATO':
        case 'SALDATO':
          return 'badge-success';
        case 'NON_PAGATO':
          return 'badge-warning';
        case 'RIMBORSATO':
          return 'badge-danger';
        default:
          return 'badge-secondary';
      }
    }
}
