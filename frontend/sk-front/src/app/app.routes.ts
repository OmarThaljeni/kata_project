import { Routes } from '@angular/router';
import { LoginComponent } from './features/auth/login/login';
import { Signup } from './features/auth/signup/signup';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'signup', component: Signup },

  { 
    path: 'auctions', 
    loadComponent: () => import('../app/features/auction/auction-list/auction-list').then(m => m.AuctionListComponent),
    canActivate: [authGuard]
 
 
  }
];

