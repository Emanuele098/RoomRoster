import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { RegisterRequest, Role } from '../../models/auth.model';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class RegisterComponent {
  private authService = inject(AuthService);
  private router = inject(Router);

  model: RegisterRequest = {
    name: '',
    surname: '',
    email: '',
    password: '',
    role: 'CLIENTE'
  };

  isLoading = false;
  errorMessage = '';

  onSubmit(): void {
    this.errorMessage = '';
    this.isLoading = true;

    this.authService.register(this.model).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.role === 'RECEPTIONIST' || res.role === 'AMMINISTRATORE') {
          this.router.navigate(['/reception']);
        } else {
          this.router.navigate(['/']);
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Errore durante la registrazione. Controlla i dati inseriti.';
      }
    });
  }
}
