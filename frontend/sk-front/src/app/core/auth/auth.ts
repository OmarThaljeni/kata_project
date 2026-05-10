
import { Injectable, signal, computed, inject,PLATFORM_ID } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { User } from '../models/auction.types';
import { tap } from 'rxjs';
import { Router } from '@angular/router';
import { isPlatformBrowser } from '@angular/common';
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private platformId = inject(PLATFORM_ID)
  private apiUrl = 'http://localhost:8080/api/v1/auth';

  
  private currentUserSignal = signal<User | null>(this.getUserFromStorage());

  public isAuthenticated = computed(() => !!this.currentUserSignal());
  public currentUser = this.currentUserSignal.asReadonly();


  login(credentials: any) {

  return this.http.post<LoginResponse>(`${this.apiUrl}/login`, credentials).pipe(
    tap(response => {
      if (isPlatformBrowser(this.platformId)) {
        localStorage.setItem('token', response.token); 
        localStorage.setItem('user', JSON.stringify(response.customer));
      }
      
      this.currentUserSignal.set(response.customer);
      
      this.router.navigate(['/auctions']);
    })
  );
}

  signup(data: any) {
    return this.http.post<LoginResponse>(`${this.apiUrl}/signup`, data).pipe(
      tap(response => {
        this.currentUserSignal.set(response.customer);
        
        if (isPlatformBrowser(this.platformId)) {

          localStorage.setItem('token', response.token);
          
         
          localStorage.setItem('user', JSON.stringify(response.customer));
        }
        
        this.router.navigate(['/auctions']);
      })
    );
  }

logout() {
  if (isPlatformBrowser(this.platformId)) {

    localStorage.removeItem('user');
    localStorage.removeItem('token'); 
    
   
  }
  
  this.currentUserSignal.set(null);
  this.router.navigate(['/login']);
}
  refreshUser() {
    const user = this.currentUserSignal();
   
    if (!user) return;

    this.http.get<User>(`${this.apiUrl}/customers/${user.id}`).subscribe({
      next: (updatedUser) => {
    
        this.currentUserSignal.set(updatedUser);
        
       
        if (isPlatformBrowser(this.platformId)) {
          localStorage.setItem('user', JSON.stringify(updatedUser));
        }
      },
      error: (err) => console.error('Erreur lors du rafraîchissement du profil', err)
    });
  }
updateUserLocally(updatedUser: User) {
  this.currentUserSignal.set(updatedUser);
  if (isPlatformBrowser(this.platformId)) {
     localStorage.setItem('user', JSON.stringify(updatedUser));
  }
}
 
  private getUserFromStorage(): User | null {
    if (isPlatformBrowser(this.platformId)) {
      const userStr = localStorage.getItem('user');
      return userStr ? JSON.parse(userStr) : null;
    }
    return null;
  }
}
export interface LoginResponse {
  token: string;
  customer: User;
}


