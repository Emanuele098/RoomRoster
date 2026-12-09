import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import {
  AdditionalServiceRequest,
  AdminReservationResponse,
  AdminReservationUpdateRequest,
  AdminService,
  RoomRequest,
  UsersResponse
} from '../../services/admin.service';
import { AuthService } from '../../services/auth.service';
import { AdminUserUpdateRequest, RegisterRequest, Role } from '../../models/auth.model';
import { StayStatus } from '../../models/reservation.model';
import { AdditionalService, ServicePricingType } from '../../models/service.model';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './admin.html',
  styleUrl: './admin.css'
})
export class AdminComponent implements OnInit {
  private adminService = inject(AdminService);
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);
  private route = inject(ActivatedRoute);

  activeTab: 'users' | 'rooms' | 'services' | 'reservations' = 'users';

  // Corrispondenza tra segmento di URL e scheda
  private readonly tabFromUrl: Record<string, 'users' | 'rooms' | 'services' | 'reservations'> = {
    utenti: 'users',
    camere: 'rooms',
    servizi: 'services',
    prenotazioni: 'reservations'
  };
  users: UsersResponse[] = [];
  rooms: any[] = [];
  services: AdditionalService[] = [];
  reservations: AdminReservationResponse[] = [];

  clientSearchQuery = '';
  receptionistSearchQuery = '';
  adminSearchQuery = '';

  newReceptionist: RegisterRequest = {
    name: '',
    surname: '',
    email: '',
    password: ''
  };

  editingUser: UsersResponse | null = null;
  editUserForm: AdminUserUpdateRequest = {
    name: '',
    surname: '',
    email: '',
    password: '',
    role: 'CLIENTE'
  };

  newService: AdditionalServiceRequest = {
    name: '',
    price: 15,
    pricingType: 'PER_NOTTE',
    description: ''
  };

  editingService: AdditionalService | null = null;
  editServiceForm: AdditionalServiceRequest = {
    name: '',
    price: 15,
    pricingType: 'PER_NOTTE',
    description: ''
  };

  statusFilter: 'ALL' | StayStatus = 'ALL';
  searchQuery = '';

  editingReservation: AdminReservationResponse | null = null;
  editForm: AdminReservationUpdateRequest = {
    roomId: 0,
    checkIn: '',
    checkOut: '',
    guestsCount: 1
  };

  editingRoom: any | null = null;
  editRoomForm: RoomRequest = {
    roomNumber: '',
    type: 'SINGOLA',
    priceForNight: 80,
    maxGuests: 1,
    description: ''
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
    this.route.paramMap.subscribe(params => {
      this.activeTab = this.tabFromUrl[params.get('tab') ?? ''] ?? 'users';
      this.cdr.detectChanges();
    });
    this.loadUsers();
    this.loadRooms();
    this.loadServices();
    this.loadReservations();
  }

  get clients(): UsersResponse[] {
    const q = this.clientSearchQuery.trim().toLowerCase();
    return this.users
      .filter(u => u.role === 'CLIENTE')
      .filter(u => !q ||
        u.name.toLowerCase().includes(q) ||
        u.surname.toLowerCase().includes(q) ||
        u.email.toLowerCase().includes(q)
      );
  }

  get receptionists(): UsersResponse[] {
    const q = this.receptionistSearchQuery.trim().toLowerCase();
    return this.users
      .filter(u => u.role === 'RECEPTIONIST')
      .filter(u => !q ||
        u.name.toLowerCase().includes(q) ||
        u.surname.toLowerCase().includes(q) ||
        u.email.toLowerCase().includes(q)
      );
  }

  isCurrentUser(user: UsersResponse): boolean {
    const me = this.authService.currentUserEmail();
    return !!me && me.toLowerCase() === user.email.toLowerCase();
  }

  get administrators(): UsersResponse[] {
    const q = this.adminSearchQuery.trim().toLowerCase();
    return this.users
      .filter(u => u.role === 'AMMINISTRATORE')
      .filter(u => !q ||
        u.name.toLowerCase().includes(q) ||
        u.surname.toLowerCase().includes(q) ||
        u.email.toLowerCase().includes(q)
      );
  }

  get totalManagedAccountsCount(): number {
    return this.users.length;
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
      .filter(r => r.paymentStatus === 'PAGATO' || r.paymentStatus === 'SALDATO')
      .reduce((sum, r) => sum + (r.paymentStatus === 'SALDATO' ? r.totalPrice : r.depositAmount), 0);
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

  loadServices(): void {
    this.adminService.getAllServices().subscribe({
      next: (data) => {
        this.services = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Errore nel caricamento dei servizi extra';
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

  // ==================== AZIONI CLIENTI & RECEPTIONIST ====================

  addReceptionist(): void {
    this.clearMessages();
    this.adminService.createReceptionist(this.newReceptionist).subscribe({
      next: (created) => {
        this.users = [...this.users, created];
        this.successMessage = `Profilo Receptionist per ${created.name} ${created.surname} creato con successo!`;
        this.newReceptionist = { name: '', surname: '', email: '', password: '' };
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Errore nella creazione del receptionist';
        this.cdr.detectChanges();
      }
    });
  }

  openEditUser(user: UsersResponse): void {
    this.clearMessages();
    if (this.isCurrentUser(user)) {
      this.errorMessage = 'Non puoi modificare il tuo stesso profilo da questa sezione';
      this.cdr.detectChanges();
      return;
    }
    this.editingUser = user;
    this.editUserForm = {
      name: user.name,
      surname: user.surname,
      email: user.email,
      password: '',
      role: user.role
    };
    this.cdr.detectChanges();
  }

  closeEditUser(): void {
    this.editingUser = null;
    this.cdr.detectChanges();
  }

  saveUserEdit(): void {
    if (!this.editingUser) return;

    this.clearMessages();
    this.adminService.updateUser(this.editingUser.id, this.editUserForm).subscribe({
      next: (updated) => {
        this.users = this.users.map(u => u.id === updated.id ? updated : u);
        const labels: Record<Role, string> = {
          CLIENTE: 'Cliente',
          RECEPTIONIST: 'Receptionist',
          AMMINISTRATORE: 'Amministratore'
        };
        this.successMessage = `Profilo ${labels[updated.role]} (${updated.name} ${updated.surname}) aggiornato con successo`;
        this.editingUser = null;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile aggiornare il profilo';
        this.cdr.detectChanges();
      }
    });
  }

  removeUser(user: UsersResponse): void {
    const label = user.role === 'RECEPTIONIST' ? 'il receptionist' : 'il cliente';
    if (!confirm(`Sei sicuro di voler eliminare definitivamente ${label} ${user.name} ${user.surname}?`)) {
      return;
    }

    this.clearMessages();
    this.adminService.deleteUser(user.id).subscribe({
      next: () => {
        this.users = this.users.filter(u => u.id !== user.id);
        if (this.editingUser?.id === user.id) {
          this.editingUser = null;
        }
        this.successMessage = `${user.name} ${user.surname} eliminato con successo`;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile eliminare l\'account';
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== AZIONI CAMERE ====================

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
          if (this.editingRoom?.id === roomId) {
            this.editingRoom = null;
          }
          this.successMessage = 'Camera eliminata con successo';
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Impossibile eliminare la camera';
          this.cdr.detectChanges();
        }
      });
    }

  openEditRoom(room: any): void {
      this.clearMessages();
      this.editingRoom = room;
      this.editRoomForm = {
        roomNumber: room.roomNumber,
        type: room.type,
        priceForNight: room.priceForNight,
        maxGuests: room.maxGuests,
        description: room.description || ''
      };
      this.cdr.detectChanges();
    }

    closeEditRoom(): void {
      this.editingRoom = null;
      this.cdr.detectChanges();
    }

    saveRoomEdit(): void {
      if (!this.editingRoom) return;
      this.clearMessages();
      this.adminService.updateRoom(this.editingRoom.id, this.editRoomForm).subscribe({
        next: (updated) => {
          this.rooms = this.rooms.map(r => r.id === updated.id ? updated : r);
          this.successMessage = `Camera ${updated.roomNumber} aggiornata con successo!`;
          this.editingRoom = null;
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Errore nella modifica della camera';
          this.cdr.detectChanges();
        }
      });
    }

  // ==================== AZIONI SERVIZI EXTRA ====================

  getPricingTypeLabel(type?: ServicePricingType): string {
    switch (type) {
      case 'PER_NOTTE': return 'Per Notte';
      case 'PER_PERSONA_PER_NOTTE': return 'Per Persona / Notte';
      default: return 'Fisso a Soggiorno';
    }
  }

  addService(): void {
    this.clearMessages();
    this.adminService.createService(this.newService).subscribe({
      next: (created) => {
        this.services = [...this.services, created];
        this.successMessage = `Servizio "${created.name}" creato con successo!`;
        this.newService = { name: '', price: 15, pricingType: 'PER_NOTTE', description: '' };
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Errore nella creazione del servizio';
        this.cdr.detectChanges();
      }
    });
  }

  openEditService(svc: AdditionalService): void {
    this.clearMessages();
    this.editingService = svc;
    this.editServiceForm = {
      name: svc.name,
      price: svc.price,
      pricingType: svc.pricingType || 'PER_NOTTE',
      description: svc.description
    };
    this.cdr.detectChanges();
  }

  closeEditService(): void {
    this.editingService = null;
    this.cdr.detectChanges();
  }

  saveServiceEdit(): void {
    if (!this.editingService) return;
    this.clearMessages();
    this.adminService.updateService(this.editingService.id, this.editServiceForm).subscribe({
      next: (updated) => {
        this.services = this.services.map(s => s.id === updated.id ? updated : s);
        this.successMessage = `Servizio "${updated.name}" aggiornato con successo!`;
        this.editingService = null;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Errore nella modifica del servizio';
        this.cdr.detectChanges();
      }
    });
  }

  removeService(svc: AdditionalService): void {
    if (!confirm(`Vuoi eliminare il servizio "${svc.name}"?`)) return;
    this.clearMessages();
    this.adminService.deleteService(svc.id).subscribe({
      next: () => {
        this.services = this.services.filter(s => s.id !== svc.id);
        if (this.editingService?.id === svc.id) {
          this.editingService = null;
        }
        this.successMessage = `Servizio "${svc.name}" eliminato`;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Impossibile eliminare il servizio';
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== AZIONI PRENOTAZIONI ====================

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
    const msg = (res.paymentStatus === 'PAGATO' || res.paymentStatus === 'SALDATO')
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
