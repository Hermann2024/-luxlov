import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { LoginComponent } from './components/auth/login/login.component';
import { RegisterComponent } from './components/auth/register/register.component';
import { SwipeComponent } from './components/swipe/swipe.component';
import { ChatComponent } from './components/chat/chat.component';
import { ProfileComponent } from './components/profile/profile.component';
import { SubscriptionComponent } from './components/subscription/subscription.component';

import { AuthGuard } from './guards/auth.guard';

const routes: Routes = [
  { path: '', redirectTo: '/swipe', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { 
    path: 'swipe', 
    component: SwipeComponent, 
    canActivate: [AuthGuard] 
  },
  { 
    path: 'chat', 
    component: ChatComponent, 
    canActivate: [AuthGuard] 
  },
  { 
    path: 'chat/:matchId', 
    component: ChatComponent, 
    canActivate: [AuthGuard] 
  },
  { 
    path: 'profile', 
    component: ProfileComponent, 
    canActivate: [AuthGuard] 
  },
  { 
    path: 'subscription', 
    component: SubscriptionComponent, 
    canActivate: [AuthGuard] 
  },
  { path: '**', redirectTo: '/swipe' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { } 