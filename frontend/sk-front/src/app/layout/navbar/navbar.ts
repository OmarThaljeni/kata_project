import { Component, effect, inject, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../core/auth/auth';
import { Subscription } from 'rxjs';
import { SseService } from '../../core/services/sse.service';
import { User } from '../../core/models/auction.types';


@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './navbar.html'
})
export class NavbarComponent  {
  

  authService = inject(AuthService);
private sseService = inject(SseService);
  
  private sub?: Subscription;

  constructor() {
    
   effect((onCleanup) => {
      const user = this.authService.currentUser();

      if (user) {
        
        const subscription = this.sseService.getCustomerUpdates(user.id).subscribe({
          next: (updatedUser: User) => {
    
            
            this.authService.updateUserLocally(updatedUser);
          },
          error: (err) => console.error('Erreur SSE Budget', err)
        });
        onCleanup(() => {
          
          subscription.unsubscribe();
        });
      }
    });
  }
  

  logout() {
      this.authService.logout();
  }
  

 
}