import { Component, inject } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import {  RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';

import { Auth } from '../../services/auth';
import { VerifyOtpRequest } from '../../models/verify-otp-request';

@Component({
  selector: 'app-verify-otp',
  standalone: true,
  imports: [
  ReactiveFormsModule,
  MatCardModule,
  MatButtonModule,
  MatInputModule,
  MatFormFieldModule,
  RouterLink
  ],
  templateUrl: './verify-otp.html',
  styleUrl: './verify-otp.css'
})
export class VerifyOtp {

  private fb = inject(FormBuilder);
  private auth = inject(Auth);
  private router = inject(Router);

  otpForm: FormGroup = this.fb.group({

    email: ['', [Validators.required, Validators.email]],

    otp: ['', Validators.required]

  });

  verifyOtp() {

    if (this.otpForm.invalid) {
      return;
    }

    const request: VerifyOtpRequest = this.otpForm.value;

    this.auth.verifyOtp(request).subscribe({

     next: (response) => {

  alert(response);

  if (response === 'Email verified successfully') {

    this.router.navigate(['/login']);

  }

},

      error: (err) => {

        alert(err.error);

      }

    });

  }

}