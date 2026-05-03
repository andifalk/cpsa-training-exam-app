import { Injectable, NgZone, inject } from '@angular/core';
import { Subject } from 'rxjs';
import type { Client } from '@stomp/stompjs';
import { environment } from '../environments/environment';
@Injectable({providedIn:'root'})
export class WsService {
  private zone = inject(NgZone);
  private events = new Subject<unknown>();
  events$ = this.events.asObservable();
  private client?: Client;

  async connect(){
    if(this.client?.active) return;
    const { Client } = await import('@stomp/stompjs');
    this.client = new Client({ brokerURL: environment.wsUrl, reconnectDelay: 2000 });
    this.client.onConnect = () => this.client?.subscribe('/topic/exam', message => this.zone.run(() => this.events.next(this.parse(message.body))));
    this.client.activate();
  }
  private parse(body:string):unknown{
    try { return JSON.parse(body); }
    catch { return undefined; }
  }
}
