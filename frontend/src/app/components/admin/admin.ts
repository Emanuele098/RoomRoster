import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  AdminReservationResponse,
  AdminReservationUpdateRequest,
  AdminService,
  RoomRequest,
  UsersResponse
} from '../../services/admin.service';
import { Role } from '../../models/auth.model';
import { StayStatus } from '../../models/reservation.model';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin.html',
  styleUrl: './admin.css'
})
export class AdminComponent implements OnInit {
  private adminService = inject(AdminService);
  private cdr = inject(ChangeDetectorRef);

  activeTab: 'users' | 'rooms' | 'reservations' = 'users';
  users: UsersResponse[] = [];
  rooms: any[] = [];
  reservations: AdminReservationResponse[] = [];

  statusFilter: 'ALL' | StayStatus = 'ALL';
  searchQuery = '';

  // Stato modifica prenotazione
  editingReservation: AdminReservationResponse | null = null;
  editForm: AdminReservationUpdateRequest = {
    roomId: 0,
    checkIn: '',
    checkOut: '',
    guestsCount: 1
  };

  newRoom: RoomRequest = {
    roomNumber: '',
    type: 'SINGOLA',
    priceForNight: 80,
    maxGuests: 1,
    description: ''
  };

  successMessage = '';
  errorMessage = '';

  ngOnInit(): void {
    this.loadUsers();
    this.loadRooms();
    this.loadReservations();
  }

  get filteredReservations(): AdminReservationResponse[] {
    return this.reservations.filter(r => {
      const matchesStatus = this.statusFilter === 'ALL' || r.stayStatus === this.statusFilter;
      const q = this.searchQuery.trim().toLowerCase();
      const matchesSearch = !q ||
        r.guestName.toLowerCase().includes(q) ||
        r.guestEmail.toLowerCase().includes(q) ||
        r.roomNumber.toLowerCase().includes(q) ||
        String(r.id) === q;
      return matchesStatus && matchesSearch;
    });
  }

  get activeReservationsCount(): number {
    return this.reservations.filter(r => r.stayStatus === 'CONFERMATA' || r.stayStatus === 'CHECKED_IN').length;
  }

  get totalCollectedDeposits(): number {
    return this.reservations
      .filter(r => r.paymentStatus === 'PAID')
      .reduce((sum, r) => sum + (r.stayStatus === 'CHECKED_OUT' ? r.totalPrice : r.depositAmount), 0);
  }

  loadUsers(): void {
    this.adminService.getAllUsers().subscribe({
      next: (data) => {
        this.users = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Errore nel caricamento degli utenti';
        this.cdr.detectChanges();
      }
    });
  }

  loadRooms(): void {
    this.adminService.getAllRooms().subscribe({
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

  loadReservations(): void {
    this.adminService.getAllReservations().subscribe({
      next: (data) => {
        this.reservations = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Errore nel caricamento delle prenotazioni';
        this.cdr.detectChanges();
      }
    });
  }

  changeRole(user: UsersResponse, newRole: Role): void {
    this.clearMessages();
    this.adminService.updateUserRole(user.id, newRole).subscribe({
      next: (updated) => {
        this.users = this.users.map(u => u.id === updated.id ? updated : u);
        this.successMessage = `Ruolo di ${updated.name} ${updated.surname} aggiornato a ${updated.role}`;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile aggiornare il ruolo';
        this.cdr.detectChanges();
      }
    });
  }

  removeUser(user: UsersResponse): void {
    if (!confirm(`Sei sicuro di voler eliminare definitivamente l'utente ${user.name} ${user.surname}?`)) {
      return;
    }

    this.clearMessages();
    this.adminService.deleteUser(user.id).subscribe({
      next: () => {
        this.users = this.users.filter(u => u.id !== user.id);
        this.successMessage = `Utente ${user.name} ${user.surname} eliminato con successo`;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile eliminare l\'utente';
        this.cdr.detectChanges();
      }
    });
  }

  addRoom(): void {
    this.clearMessages();
    this.adminService.createRoom(this.newRoom).subscribe({
      next: (created) => {
        this.rooms = [...this.rooms, created];
        this.successMessage = `Camera ${created.roomNumber} creata con successo!`;
        this.newRoom = { roomNumber: '', type: 'SINGOLA', priceForNight: 80, maxGuests: 1, description: '' };
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Errore nella creazione della camera';
        this.cdr.detectChanges();
      }
    });
  }

  removeRoom(roomId: number): void {
    this.clearMessages();
    this.adminService.deleteRoom(roomId).subscribe({
      next: () => {
        this.rooms = this.rooms.filter(r => r.id !== roomId);
        this.successMessage = 'Camera eliminata con successo';
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile eliminare la camera';
        this.cdr.detectChanges();
      }
    });
  }

  openEditReservation(res: AdminReservationResponse): void {
    this.clearMessages();
    this.editingReservation = res;
    this.editForm = {
      roomId: res.roomId,
      checkIn: res.checkIn,
      checkOut: res.checkOut,
      guestsCount: res.guestsCount
    };
    this.cdr.detectChanges();
  }

  closeEditReservation(): void {
    this.editingReservation = null;
    this.cdr.detectChanges();
  }

  saveReservationEdit(): void {
    if (!this.editingReservation) return;

    this.clearMessages();
    this.adminService.updateReservation(this.editingReservation.id, this.editForm).subscribe({
      next: (updated) => {
        this.reservations = this.reservations.map(r => r.id === updated.id ? updated : r);
        this.successMessage = `Prenotazione #${updated.id} aggiornata con successo (Nuovo totale: ${updated.totalPrice}€)`;
        this.editingReservation = null;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile modificare la prenotazione';
        this.cdr.detectChanges();
      }
    });
  }

  cancelReservation(res: AdminReservationResponse): void {
    const msg = res.paymentStatus === 'PAID'
      ? `Annullare la prenotazione #${res.id} di ${res.guestName}? La caparra di ${res.depositAmount}€ verrà rimborsata automaticamente su Stripe.`
      : `Annullare la prenotazione #${res.id} di ${res.guestName}?`;

    if (!confirm(msg)) {
      return;
    }

    this.clearMessages();
    this.adminService.cancelReservation(res.id).subscribe({
      next: (updated) => {
        this.reservations = this.reservations.map(r => r.id === updated.id ? updated : r);
        this.successMessage = `Prenotazione #${updated.id} annullata con successo`;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile annullare la prenotazione';
        this.cdr.detectChanges();
      }
    });
  }

  removeReservation(res: AdminReservationResponse): void {
    if (!confirm(`Eliminare definitivamente dallo storico la prenotazione #${res.id}?`)) {
      return;
    }

    this.clearMessages();
    this.adminService.deleteReservation(res.id).subscribe({
      next: () => {
        this.reservations = this.reservations.filter(r => r.id !== res.id);
        this.successMessage = `Prenotazione #${res.id} eliminata dallo storico`;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile eliminare la prenotazione';
        this.cdr.detectChanges();
      }
    });
  }

  private clearMessages(): void {
    this.successMessage = '';
    this.errorMessage = '';
    this.cdr.detectChanges();
  }
}
