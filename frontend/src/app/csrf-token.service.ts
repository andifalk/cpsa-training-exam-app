import { Injectable } from '@angular/core';

@Injectable({providedIn:'root'})
export class CsrfTokenService {
  private token: string | null = null;

  set(token: string) {
    this.token = token;
  }

  get(): string | null {
    return this.token;
  }
}
