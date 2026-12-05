import { RoomType, CleaningStatus } from './room.model';

export type PaymentStatus = 'NON_PAGATO' | 'PAGATO' | 'SALDATO' | 'RIMBORSATO';
export type StayStatus = 'CONFERMATA' | 'CHECKED_IN' | 'CHECKED_OUT' | 'CANCELLATA';

export interface ReservationRequest {
  roomId: number;
  checkIn: string;
  checkOut: string;
  guestsCount: number;
  serviceIds: number[];
}

export interface ReservationResponse {
  id: number;
  roomNumber: string;
  roomType: RoomType;
  checkIn: string;
  checkOut: string;
  guestsCount: number;
  extraServices: string[];
  totalPrice: number;
  depositAmount: number;
  paymentStatus: PaymentStatus;
  stayStatus: StayStatus;
}

export interface CheckOutResponse {
  reservationId: number;
  roomNumber: string;
  guestName: string;
  totalPrice: number;
  depositPaid: number;
  remainingBalance: number;
  paymentStatus: PaymentStatus;
  stayStatus: StayStatus;
  roomCleaningStatus: CleaningStatus;
}
