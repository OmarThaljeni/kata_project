import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth';

@Component({
  selector: 'app-signup',
 standalone: true,
  imports: [ReactiveFormsModule, CommonModule, RouterLink], 
  templateUrl: './signup.html',
  styleUrl: './signup.css',
})
export class Signup {

private fb = inject(FormBuilder);
  private authService = inject(AuthService);


  isLoading = signal(false);
  errorMessage = signal('');

  signupForm = this.fb.group({
    fullName: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(4)]], 
    budget: [0, [Validators.required, Validators.min(0)]]
  });

  onSubmit() {
    if (this.signupForm.invalid) return;

    this.isLoading.set(true);
    this.errorMessage.set('');

    this.authService.signup(this.signupForm.value).subscribe({
      next: () => {
      
        this.isLoading.set(false);
      },
      error: (err) => {
      
      const msg = err.error?.message || "Erreur lors de l'inscription";
        
        this.errorMessage.set(msg);
        this.isLoading.set(false);
      }
    });
  }
}
