import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-payment-success',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="status-container container">
      <div class="status-card card">
        <div class="icon-circle success">✅</div>
        <h2>Pagamento Riuscito con Successo!</h2>
        <p>Grazie! La caparra per il tuo soggiorno è stata versata e la tua prenotazione è confermata.</p>
        <p class="voucher-info">Abbiamo inviato una email con il voucher ufficiale e il QR Code per il check-in.</p>

        <div class="actions">
          <a routerLink="/my-reservations" class="btn btn-primary">Vedi le Mie Prenotazioni</a>
          <a routerLink="/" class="btn btn-secondary">Torna alla Home</a>
        </div>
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
export class PaymentSuccessComponent {}
