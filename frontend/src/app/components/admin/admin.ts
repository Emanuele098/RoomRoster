import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminService, RoomRequest, UsersResponse } from '../../services/admin.service';
import { Role } from '../../models/auth.model';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin.html'
})
export class AdminComponent implements OnInit {
  private adminService = inject(AdminService);
  private cdr = inject(ChangeDetectorRef);

  activeTab: 'users' | 'rooms' = 'users';
  users: UsersResponse[] = [];
  rooms: any[] = [];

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
  }

  loadUsers(): void {
    this.adminService.getAllUsers().subscribe({
      next: (data) => {
        this.users = data;
        this.cdr.detectChanges();
      },
      error: () => this.errorMessage = 'Errore nel caricamento degli utenti'
    });
  }

  loadRooms(): void {
    this.adminService.getAllRooms().subscribe({
      next: (data) => {
        this.rooms = data;
        this.cdr.detectChanges();
      },
      error: () => this.errorMessage = 'Errore nel caricamento delle camere'
    });
  }

  changeRole(user: UsersResponse, newRole: Role): void {
    this.clearMessages();
    this.adminService.updateUserRole(user.id, newRole).subscribe({
      next: (updated) => {
        this.successMessage = `Ruolo di ${updated.name} ${updated.surname} aggiornato a ${updated.role}`;
        this.loadUsers();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile aggiornare il ruolo';
      }
    });
  }

  addRoom(): void {
    this.clearMessages();
    this.adminService.createRoom(this.newRoom).subscribe({
      next: (created) => {
        this.successMessage = `Camera ${created.roomNumber} creata con successo!`;
        this.newRoom = { roomNumber: '', type: 'SINGOLA', priceForNight: 80, maxGuests: 1, description: '' };
        this.loadRooms();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Errore nella creazione della camera';
      }
    });
  }

  removeRoom(roomId: number): void {
    this.clearMessages();
    this.adminService.deleteRoom(roomId).subscribe({
      next: () => {
        this.successMessage = 'Camera eliminata con successo';
        this.loadRooms();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile eliminare la camera';
      }
    });
  }

  private clearMessages(): void {
    this.successMessage = '';
    this.errorMessage = '';
  }
}
