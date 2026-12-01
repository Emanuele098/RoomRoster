import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ReservationService } from '../../services/reservation.service';

@Component({
  selector: 'app-payment-success',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="status-container container">
      <div class="status-card card">
        @if (isConfirming) {
          <div class="icon-circle">⏳</div>
          <h2>Verifica del pagamento in corso...</h2>
          <p>Stiamo confermando la tua prenotazione e preparando il voucher.</p>
        } @else if (errorMessage) {
          <div class="icon-circle">⚠️</div>
          <h2>Pagamento ricevuto, ma verifica in sospeso</h2>
          <p>{{ errorMessage }}</p>
          <div class="actions">
            <a routerLink="/my-reservations" class="btn btn-primary">Vedi le Mie Prenotazioni</a>
          </div>
        } @else {
          <div class="icon-circle success">✅</div>
          <h2>Pagamento Riuscito con Successo!</h2>
          <p>Grazie! La caparra per il tuo soggiorno è stata versata e la tua prenotazione è confermata.</p>
          <p class="voucher-info">Abbiamo inviato una email con il voucher ufficiale e il QR Code per il check-in.</p>

          <div class="actions">
            <a routerLink="/my-reservations" class="btn btn-primary">Vedi le Mie Prenotazioni</a>
            <a routerLink="/" class="btn btn-secondary">Torna alla Home</a>
          </div>
        }
      </div>
    </div>
  `,
  styles: [`
    .status-container { display: flex; justify-content: center; padding-top: 60px; }
    .status-card { max-width: 520px; text-align: center; padding: 40px 24px; }
    .icon-circle { font-size: 54px; margin-bottom: 16px; }
    .voucher-info { color: var(--text-muted); font-size: 14px; margin: 16px 0 24px; }
    .actions { display: flex; gap: 12px; justify-content: center; }
  `]
})
export class PaymentSuccessComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private reservationService = inject(ReservationService);
  private cdr = inject(ChangeDetectorRef);

  isConfirming = true;
  errorMessage = '';

  ngOnInit(): void {
    const sessionId = this.route.snapshot.queryParamMap.get('session_id');
    if (!sessionId) {
      this.isConfirming = false;
      this.cdr.detectChanges();
      return;
    }

    this.reservationService.confirmSession(sessionId).subscribe({
      next: () => {
        this.isConfirming = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.isConfirming = false;
        this.errorMessage = err.error?.message || 'Impossibile confermare automaticamente la sessione.';
        this.cdr.detectChanges();
      }
    });
  }
}
