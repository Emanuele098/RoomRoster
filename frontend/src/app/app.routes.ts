import { Routes } from '@angular/router';
import { HomeComponent } from './components/home/home';
import { LoginComponent } from './components/login/login';
import { RegisterComponent } from './components/register/register';
import { BookingComponent } from './components/booking/booking';
import { PaymentSuccessComponent } from './components/payment-success/payment-success';
import { PaymentCancelComponent } from './components/payment-cancel/payment-cancel';
import { MyReservationsComponent } from './components/my-reservations/my-reservations';
import { ReceptionComponent } from './components/reception/reception';
import { AdminComponent } from './components/admin/admin';
import { authGuard } from './guards/auth.guard';
import { roleGuard } from './guards/role.guard';
import { adminGuard } from './guards/admin.guard';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'admin', pathMatch: 'full', redirectTo: 'admin/utenti' },
  { path: 'admin/:tab', component: AdminComponent, canActivate: [authGuard, adminGuard] },
  { path: 'booking/:id', component: BookingComponent, canActivate: [authGuard] },
  { path: 'pagamento-riuscito', component: PaymentSuccessComponent },
  { path: 'pagamento-annullato', component: PaymentCancelComponent },
  { path: 'my-reservations', component: MyReservationsComponent, canActivate: [authGuard] },
  { path: 'reception', pathMatch: 'full', redirectTo: 'reception/checkin' },
  { path: 'reception/:tab', component: ReceptionComponent, canActivate: [authGuard, roleGuard] },
  { path: '**', redirectTo: '' }
];
