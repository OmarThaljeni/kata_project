import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../core/auth/auth';
import { ToastService } from '../../../shared/toast.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './login.html'
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
private toastService = inject(ToastService);
  loginForm = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required]
  });

  errorMessage = '';

onSubmit() {
    if (this.loginForm.valid) {
      
      this.authService.login(this.loginForm.value).subscribe({
        next: () => {
        
          this.toastService.show('Connexion réussie !', 'success');
        },
        error: (err) => {
       
          
          let message = 'Une erreur est survenue';

        
          if (err.error && err.error.message) {
            message = err.error.message; 
          } 
          else if (err.status === 0) {
            message = 'Impossible de contacter le serveur';
          }

          this.toastService.show(message, 'error');
        }
      });
    } else {
        this.toastService.show('Veuillez remplir correctement le formulaire', 'info');
    }
  }
}
