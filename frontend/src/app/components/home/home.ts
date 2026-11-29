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

    this.checkIn = today.toISOString().split('T')[0];
    this.checkOut = future.toISOString().split('T')[0];

    // Cerca automaticamente al caricamento iniziale
    this.searchRooms();
  }

  searchRooms(): void {
    this.errorMessage = '';
    if (!this.checkIn || !this.checkOut) {
      this.errorMessage = 'Inserisci sia la data di check-in che di check-out';
      this.cdr.detectChanges();
      return;
    }

    if (this.checkIn >= this.checkOut) {
      this.errorMessage = 'La data di check-in deve precedere la data di check-out';
      this.cdr.detectChanges();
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
        this.errorMessage = err.error?.message || 'Errore durante la ricerca delle camere';
        this.isLoading = false;
        this.cdr.detectChanges();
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
