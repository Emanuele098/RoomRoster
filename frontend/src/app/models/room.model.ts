export type RoomType = 'SINGOLA' | 'MATRIMONIALE' | 'SUITE';
export type CleaningStatus = 'PULITA' | 'DA_PULIRE' | 'IN_PULIZIA';

export interface RoomResponse {
  id: number;
  roomNumber: string;
  type: RoomType;
  priceForNight: number;
  maxGuests: number;
  description?: string;
  cleaningStatus?: CleaningStatus;
}
