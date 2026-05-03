import { Routes } from '@angular/router';
import { LoginComponent } from './login.component';
import { ParticipantComponent } from './participant.component';
import { AdminComponent } from './admin.component';
export const routes: Routes = [ {path:'', component: LoginComponent}, {path:'participant', component: ParticipantComponent}, {path:'admin', component: AdminComponent}, {path:'**', redirectTo:''} ];
