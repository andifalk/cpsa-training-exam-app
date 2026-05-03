import { Component, NgZone, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize, switchMap } from 'rxjs';
import { ApiService } from './api.service';
@Component({standalone:true, imports:[FormsModule,NgIf], templateUrl:'./login.component.html'})
export class LoginComponent {
  private api=inject(ApiService); private router=inject(Router); private zone=inject(NgZone);
  u='';p='';au='trainer';ap='trainer123';error='';busy=false;

  register(){
    this.error='';
    const username=this.u.trim();
    if(username.length<3){this.error='Benutzername muss mindestens 3 Zeichen lang sein.'; return;}
    if(this.p.length<6){this.error='Passwort muss mindestens 6 Zeichen lang sein.'; return;}
    this.busy=true;
    this.api.csrf().pipe(
      switchMap(()=>this.api.register(username,this.p)),
      switchMap(()=>this.api.csrf()),
      switchMap(()=>this.api.login(username,this.p)),
      finalize(()=>this.busy=false)
    ).subscribe({next:()=>this.navigateTo('/participant'),error:e=>this.setError(e,'Registrierung fehlgeschlagen')});
  }

  login(admin:boolean){
    this.error='';
    const username=admin?this.au:this.u.trim();
    const password=admin?this.ap:this.p;
    this.busy=true;
    this.api.csrf().pipe(
      switchMap(()=>this.api.login(username,password)),
      finalize(()=>this.busy=false)
    ).subscribe({next:()=>this.navigateTo(admin?'/admin':'/participant'),error:e=>this.setError(e,'Login fehlgeschlagen')});
  }

  private setError(e:any,fallback:string){this.error=e.error?.error ?? e.error?.message ?? fallback;}
  private navigateTo(path:string){this.zone.run(()=>this.router.navigateByUrl(path).then(ok=>{if(!ok) window.location.assign(path);}));}
}
