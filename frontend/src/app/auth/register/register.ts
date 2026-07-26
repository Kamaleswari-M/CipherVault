import { Component, inject } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { Auth } from '../../services/auth';
import { RegisterRequest } from '../../models/register-request';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [
  ReactiveFormsModule,
  MatCardModule,
  MatButtonModule,
  MatInputModule,
  MatFormFieldModule,
  MatIconModule,
  RouterLink
],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class Register {

  private fb = inject(FormBuilder);
  private auth = inject(Auth);
  private router = inject(Router);

  registerForm: FormGroup = this.fb.group({

    name: ['', Validators.required],

    email: ['', [Validators.required, Validators.email]],

    password: ['', Validators.required]

  });

  register() {

    if (this.registerForm.invalid) {
      return;
    }

    const request: RegisterRequest = this.registerForm.value;

    this.auth.register(request).subscribe({

      next: () => {

        alert('Registration Successful! Please verify your OTP.');

        this.router.navigate(['/verify-otp']);

      },

      error: (err) => {

        alert(err.error);

      }

    });

  }

}