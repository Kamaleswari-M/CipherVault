import { Routes } from '@angular/router';

import { Register } from './auth/register/register';
import { VerifyOtp } from './auth/verify-otp/verify-otp';
import { Login } from './auth/login/login';
import { Dashboard } from './dashboard/dashboard';

export const routes: Routes = [

  {
    path: '',
    redirectTo: 'register',
    pathMatch: 'full'
  },

  {
    path: 'register',
    component: Register
  },

  {
    path: 'verify-otp',
    component: VerifyOtp
  },

  {
    path: 'login',
    component: Login
  },
  
  {
  path: 'forgot-password',

  loadComponent: () =>
    import('./auth/forgot-password/forgot-password')
      .then(m => m.ForgotPassword)
},
  {
    path: 'dashboard',
    component: Dashboard
  },

  {
    path: '**',
    redirectTo: 'register'
  }

];