import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ReservationService } from '../../services/reservation.service';
import { AuthService } from '../../services/auth.service';
import { RoomService } from '../../services/room.service';
import { RoomResponse } from '../../models/room.model';
import { AdditionalService } from '../../models/service.model';

@Component({
  selector: 'app-booking',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './booking.html',
  styleUrl: './booking.css'
})
export class BookingComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private reservationService = inject(ReservationService);
  private authService = inject(AuthService);
  private roomService = inject(RoomService);
  private cdr = inject(ChangeDetectorRef);

  roomId!: number;
  checkIn: string = '';
  checkOut: string = '';
  guests: number = 1;

  room?: RoomResponse;
  nights: number = 1;

  // Servizi aggiuntivi disponibili per l'upselling
  availableServices: (AdditionalService & { selected: boolean })[] = [
    { id: 1, name: 'Colazione a Buffet', price: 15, description: 'Colazione continentale dolce e salata servita ogni mattina', selected: false },
    { id: 2, name: 'Ingresso Spa & Benessere', price: 35, description: 'Percorso benessere di 2 ore con sauna, idromassaggio e tisaneria', selected: false },
    { id: 3, name: 'Parcheggio Coperto', price: 10, description: 'Posto auto custodito nel garage privato dell\'hotel', selected: false }
  ];

  isLoading = false;
  errorMessage = '';

  ngOnInit(): void {
    this.roomId = Number(this.route.snapshot.paramMap.get('id'));
    this.route.queryParams.subscribe(params => {
      this.checkIn = params['checkIn'] || '';
      this.checkOut = params['checkOut'] || '';
      this.guests = Number(params['guests']) || 1;

      this.calculateNights();
      this.loadRoomInfo();
    });
  }

  private calculateNights(): void {
    if (this.checkIn && this.checkOut) {
      const d1 = new Date(this.checkIn);
      const d2 = new Date(this.checkOut);
      const diffTime = Math.abs(d2.getTime() - d1.getTime());
      this.nights = Math.max(1, Math.ceil(diffTime / (1000 * 60 * 60 * 24)));
    }
  }

  private loadRoomInfo(): void {
    // Cerca la camera tra quelle disponibili
    this.roomService.findAvailableRooms(this.checkIn, this.checkOut, this.guests).subscribe({
      next: (rooms) => {
        this.room = rooms.find(r => r.id === this.roomId) || {
          id: this.roomId,
          number: '101',
          type: 'SINGOLA',
          priceForNight: 80,
          maxGuests: this.guests
        };
        this.cdr.detectChanges();
      },
      error: () => {
        // Fallback default
        this.room = {
          id: this.roomId,
          number: '101',
          type: 'SINGOLA',
          priceForNight: 80,
          maxGuests: this.guests
        };
        this.cdr.detectChanges();
      }
    });
  }

  get roomTotal(): number {
    return (this.room?.priceForNight || 0) * this.nights;
  }

  get servicesTotal(): number {
    return this.availableServices
      .filter(s => s.selected)
      .reduce((sum, s) => sum + s.price, 0);
  }

  get totalPrice(): number {
    return this.roomTotal + this.servicesTotal;
  }

  get depositAmount(): number {
    return Math.round(this.totalPrice * 0.30 * 100) / 100;
  }

  confirmAndPay(): void {
    if (!this.authService.isLoggedIn()) {
      alert('Effettua il login per completare la prenotazione.');
      this.router.navigate(['/login']);
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    const selectedServiceIds = this.availableServices
      .filter(s => s.selected)
      .map(s => s.id);

    const request = {
      roomId: this.roomId,
      checkIn: this.checkIn,
      checkOut: this.checkOut,
      guestsCount: this.guests,
      serviceIds: selectedServiceIds
    };

    // 1. Crea la prenotazione nel backend
    this.reservationService.createReservation(request).subscribe({
      next: (reservation) => {
        // 2. Avvia la sessione di checkout Stripe
        this.reservationService.checkout(reservation.id).subscribe({
          next: (checkoutRes) => {
            // Reindirizza il browser direttamente a Stripe
            window.location.href = checkoutRes.checkoutUrl;
          },
          error: (err) => {
            this.isLoading = false;
            this.errorMessage = 'Prenotazione creata ma errore nell\'avvio del pagamento Stripe.';
          }
        });
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Impossibile completare la prenotazione. La camera potrebbe essere già occupata.';
      }
    });
  }
}
