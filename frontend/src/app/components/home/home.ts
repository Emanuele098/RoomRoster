import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { RoomService } from '../../services/room.service';
import { RoomResponse, RoomType } from '../../models/room.model';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class HomeComponent implements OnInit {
  private roomService = inject(RoomService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  checkIn: string = '';
  checkOut: string = '';
  guests: number = 1;
  selectedType: RoomType | '' = '';

  availableRooms: RoomResponse[] = [];
  isLoading = false;
  hasSearched = false;
  errorMessage = '';

  ngOnInit(): void {
    // Imposta date di default: oggi e tra 3 giorni
    const today = new Date();
    const future = new Date();
    future.setDate(today.getDate() + 3);

    this.checkIn = this.formatLocalDate(today);
    this.checkOut = this.formatLocalDate(future);

    // Cerca automaticamente al caricamento iniziale
    this.searchRooms();
  }

  // Formatta una data in YYYY-MM-DD usando il fuso orario locale
  private formatLocalDate(date: Date): string {
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2, '0');
    const d = String(date.getDate()).padStart(2, '0');
    return `${y}-${m}-${d}`;
  }

  // In caso di errore: mostra il messaggio e svuota i risultati (0 camere)
  private showSearchError(message: string): void {
    this.errorMessage = message;
    this.availableRooms = [];
    this.isLoading = false;
    this.cdr.detectChanges();
  }

  searchRooms(): void {
    this.errorMessage = '';
    if (!this.checkIn || !this.checkOut) {
      this.showSearchError('Inserisci sia la data di check-in che di check-out');
      return;
    }

    if (this.checkIn < this.formatLocalDate(new Date())) {
      this.showSearchError('La data di check-in non può essere nel passato');
      return;
    }

    if (this.checkIn >= this.checkOut) {
      this.showSearchError('La data di check-in deve precedere la data di check-out');
      return;
    }

    this.isLoading = true;
    this.hasSearched = true;
    this.cdr.detectChanges();

    const typeParam = this.selectedType ? (this.selectedType as RoomType) : undefined;

    this.roomService.findAvailableRooms(this.checkIn, this.checkOut, this.guests, typeParam).subscribe({
      next: (rooms) => {
        this.availableRooms = rooms;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.showSearchError(err.error?.message || 'Errore durante la ricerca delle camere');
      }
    });
  }

  goToBooking(room: RoomResponse): void {
    this.router.navigate(['/booking', room.id], {
      queryParams: {
        checkIn: this.checkIn,
        checkOut: this.checkOut,
        guests: this.guests
      }
    });
  }

  getRoomBadgeClass(type: RoomType): string {
    switch (type) {
      case 'SUITE': return 'badge-gold';
      case 'MATRIMONIALE': return 'badge-info';
      default: return 'badge-secondary';
    }
  }
}
