import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ReservationService } from '../../services/reservation.service';
import { AuthService } from '../../services/auth.service';
import { RoomService } from '../../services/room.service';
import { AdditionalServiceService } from '../../services/additional-service.service';
import { RoomResponse } from '../../models/room.model';
import { AdditionalService, ServicePricingType } from '../../models/service.model';

@Component({
  selector: 'app-booking',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './booking.html',
  styleUrl: './booking.css'
})
export class BookingComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private reservationService = inject(ReservationService);
  private authService = inject(AuthService);
  private roomService = inject(RoomService);
  private additionalServiceService = inject(AdditionalServiceService);
  private cdr = inject(ChangeDetectorRef);

  roomId!: number;
  checkIn: string = '';
  checkOut: string = '';
  guests: number = 1;

  room?: RoomResponse;
  nights: number = 1;

  availableServices: (AdditionalService & { selected: boolean })[] = [];

  isLoadingRoom = true;
  isLoading = false;
  errorMessage = '';

  ngOnInit(): void {
    this.roomId = Number(this.route.snapshot.paramMap.get('id'));
    this.loadServices();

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
      const diffTime = d2.getTime() - d1.getTime();
      this.nights = Math.max(1, Math.ceil(diffTime / (1000 * 60 * 60 * 24)));
    }
  }

  private loadServices(): void {
    this.additionalServiceService.getAllServices().subscribe({
      next: (services) => {
        this.availableServices = services.map(s => ({ ...s, selected: false }));
        this.cdr.detectChanges();
      },
      error: () => {
        this.availableServices = [];
        this.cdr.detectChanges();
      }
    });
  }

  private loadRoomInfo(): void {
    if (!this.checkIn || !this.checkOut) {
      this.isLoadingRoom = false;
      this.room = undefined;
      this.errorMessage = 'Date di soggiorno mancanti. Torna alla ricerca per selezionare check-in e check-out.';
      this.cdr.detectChanges();
      return;
    }

    this.isLoadingRoom = true;
    this.errorMessage = '';

    this.roomService.findAvailableRooms(this.checkIn, this.checkOut, this.guests).subscribe({
      next: (rooms) => {
        const found = rooms.find(r => r.id === this.roomId);
        if (!found) {
          this.room = undefined;
          this.errorMessage = 'La camera selezionata non è più disponibile per le date o il numero di ospiti scelti.';
        } else {
          this.room = found;
        }
        this.isLoadingRoom = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.room = undefined;
        this.isLoadingRoom = false;
        this.errorMessage = 'Errore nel caricamento dei dettagli della camera. Riprova più tardi.';
        this.cdr.detectChanges();
      }
    });
  }

  getServiceUnitLabel(type?: ServicePricingType): string {
    switch (type) {
      case 'PER_NOTTE': return '/ notte';
      case 'PER_PERSONA_PER_NOTTE': return '/ persona / notte';
      default: return '/ soggiorno';
    }
  }

  calculateServiceTotal(service: AdditionalService): number {
    switch (service.pricingType) {
      case 'PER_NOTTE':
        return service.price * this.nights;
      case 'PER_PERSONA_PER_NOTTE':
        return service.price * this.nights * this.guests;
      default:
        return service.price;
    }
  }

  get roomTotal(): number {
    return (this.room?.priceForNight || 0) * this.nights;
  }

  get servicesTotal(): number {
    return this.availableServices
      .filter(s => s.selected)
      .reduce((sum, s) => sum + this.calculateServiceTotal(s), 0);
  }

  get totalPrice(): number {
    return this.roomTotal + this.servicesTotal;
  }

  get depositAmount(): number {
    return Math.round(this.totalPrice * 0.30 * 100) / 100;
  }

  confirmAndPay(): void {
    if (!this.room) {
      return;
    }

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

    this.reservationService.createReservation(request).subscribe({
      next: (reservation) => {
        this.reservationService.checkout(reservation.id).subscribe({
          next: (checkoutRes) => {
            window.location.href = checkoutRes.checkoutUrl;
          },
          error: () => {
            this.isLoading = false;
            this.errorMessage = 'Prenotazione creata ma errore nell\'avvio del pagamento Stripe.';
            this.cdr.detectChanges();
          }
        });
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Impossibile completare la prenotazione. La camera potrebbe essere già occupata.';
        this.cdr.detectChanges();
      }
    });
  }
}
