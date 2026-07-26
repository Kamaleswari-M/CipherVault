import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';

import { Auth } from '../../services/auth';

@Component({
  selector: 'app-forgot-password',
  standalone: true,

  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatInputModule,
    MatFormFieldModule
  ],

  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.css'
})
export class ForgotPassword {

  private fb = inject(FormBuilder);
  private auth = inject(Auth);
  private router = inject(Router);

  otpSent = false;

  forgotForm: FormGroup = this.fb.group({

    email: [
      '',
      [
        Validators.required,
        Validators.email
      ]
    ],

    otp: [''],

    newPassword: [''],

    confirmPassword: ['']

  });


  // =====================================
  // SEND RESET OTP
  // =====================================

  sendOtp() {

    const email =
      this.forgotForm.get('email')?.value;

    if (!email) {

      alert('Please enter your email.');

      return;
    }

    this.auth.forgotPassword(email)
      .subscribe({

        next: (response) => {

          alert(response);

          this.otpSent = true;

        },

        error: (err) => {

          console.log(err);

          alert(
            err.error ||
            'Unable to send OTP'
          );

        }

      });

  }


  // =====================================
  // RESET PASSWORD
  // =====================================

  resetPassword() {

    const email =
      this.forgotForm.get('email')?.value;

    const otp =
      this.forgotForm.get('otp')?.value;

    const newPassword =
      this.forgotForm.get('newPassword')?.value;

    const confirmPassword =
      this.forgotForm.get('confirmPassword')?.value;


    if (!otp || !newPassword || !confirmPassword) {

      alert('Please fill all fields.');

      return;
    }


    if (newPassword !== confirmPassword) {

      alert('Passwords do not match.');

      return;
    }


    const request = {

      email: email,

      otp: otp,

      newPassword: newPassword

    };


    this.auth.resetPassword(request)
      .subscribe({

        next: (response) => {

          alert(response);

          this.router.navigate(['/login']);

        },

        error: (err) => {

          console.log(err);

          alert(
            err.error ||
            'Password reset failed'
          );

        }

      });

  }

}