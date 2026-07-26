import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

import { RegisterRequest } from '../models/register-request';
import { LoginRequest } from '../models/login-request';
import { VerifyOtpRequest } from '../models/verify-otp-request';

@Injectable({
  providedIn: 'root'
})
export class Auth {

  private http = inject(HttpClient);


  // =========================
  // REGISTER
  // =========================

  register(request: RegisterRequest): Observable<string> {

    return this.http.post(
      `${environment.apiUrl}/auth/register`,
      request,
      { responseType: 'text' }
    );

  }


  // =========================
  // VERIFY REGISTRATION OTP
  // =========================

  verifyOtp(request: VerifyOtpRequest): Observable<string> {

    return this.http.post(
      `${environment.apiUrl}/auth/verify-otp`,
      request,
      { responseType: 'text' }
    );

  }


  // =========================
  // LOGIN
  // =========================

  login(request: LoginRequest): Observable<string> {

    return this.http.post(
      `${environment.apiUrl}/auth/login`,
      request,
      { responseType: 'text' }
    );

  }


  // =========================
  // FORGOT PASSWORD
  // =========================

  forgotPassword(email: string): Observable<string> {

    return this.http.post(
      `${environment.apiUrl}/auth/forgot-password`,
      { email },
      { responseType: 'text' }
    );

  }


  // =========================
  // RESET PASSWORD
  // =========================

  resetPassword(data: {
    email: string;
    otp: string;
    newPassword: string;
  }): Observable<string> {

    return this.http.post(
      `${environment.apiUrl}/auth/reset-password`,
      data,
      { responseType: 'text' }
    );

  }

}