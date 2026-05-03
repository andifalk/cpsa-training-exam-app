import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map, tap } from 'rxjs';
import { AdminState, Distribution, PublicQuestion, SessionState, UserDto } from './models';
import { CsrfTokenService } from './csrf-token.service';
import { environment } from '../environments/environment';

@Injectable({providedIn:'root'})
export class ApiService {
  private http = inject(HttpClient);
  private csrfToken = inject(CsrfTokenService);
  private noCache(){return {params:{_:Date.now().toString()}, headers:{'Cache-Control':'no-cache','Pragma':'no-cache'}};}
  private url(path:string){return `${environment.apiUrl}${path}`;}
  private json<T>(){return map((body:string)=>{
    try { return JSON.parse(body) as T; }
    catch { throw { error: { error: 'Backend-Antwort war kein JSON. Bitte prüfen, ob das Backend unter der konfigurierten URL erreichbar ist.' } }; }
  });}
  csrf(){return this.http.get<{token:string}>(this.url('/auth/csrf')).pipe(tap(({token})=>this.csrfToken.set(token)));}
  register(username:string,password:string){return this.http.post<UserDto>(this.url('/auth/register'),{username,password});}
  login(username:string,password:string){return this.http.post<UserDto>(this.url('/auth/login'),{username,password});}
  me(){return this.http.get<UserDto>(this.url('/auth/me'));}
  logout(){return this.http.post<void>(this.url('/auth/logout'),{});}
  state(){return this.http.get<SessionState>(this.url('/exam/state'), this.noCache());}
  publicState(){return this.http.get<SessionState>(this.url('/exam/public-state'), this.noCache());}
  answer(selections:Record<string,string>){return this.http.post<SessionState>(this.url('/exam/answer'),{selections});}
  adminState(){return this.http.get(this.url('/admin/state'),{...this.noCache(),responseType:'text'}).pipe(this.json<AdminState>());}
  questions(){return this.http.get<PublicQuestion[]>(this.url('/admin/questions'));}
  reset(){return this.http.post(this.url('/admin/reset'),{},{responseType:'text'}).pipe(this.json<AdminState>());}
  open(number:number){return this.http.post(this.url(`/admin/questions/${number}/open`),{},{responseType:'text'}).pipe(this.json<AdminState>());}
  next(){return this.http.post(this.url('/admin/next'),{},{responseType:'text'}).pipe(this.json<AdminState>());}
  results(){return this.http.post(this.url('/admin/results'),{},{responseType:'text'}).pipe(this.json<Distribution>());}
  reveal(){return this.http.post(this.url('/admin/reveal'),{},{responseType:'text'}).pipe(this.json<Distribution>());}
}
