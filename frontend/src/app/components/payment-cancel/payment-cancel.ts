import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-payment-cancel',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="status-container container">
      <div class="status-card card">
        <div class="icon-circle cancel">❌</div>
        <h2>Pagamento Annullato</h2>
        <p>La transazione su Stripe è stata interrotta e nessun importo è stato prelevato.</p>
        <p class="voucher-info">La tua prenotazione è rimasta in stato non pagato. Puoi riprovare quando vuoi.</p>
        
        <div class="actions">
          <a routerLink="/" class="btn btn-primary">Riprova Prenotazione</a>
          <a routerLink="/my-reservations" class="btn btn-secondary">Le Mie Prenotazioni</a>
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
export class PaymentCancelComponent {}
