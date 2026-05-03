import { ChangeDetectorRef, Component, NgZone, OnDestroy, OnInit, inject } from '@angular/core';
import { NgFor, NgIf, NgClass } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subscription, catchError, interval, switchMap } from 'rxjs';
import { ApiService } from './api.service';
import { WsService } from './ws.service';
import { PublicQuestion, SessionState } from './models';
@Component({standalone:true, imports:[NgIf,NgFor,NgClass,FormsModule], templateUrl:'./participant.component.html'})
export class ParticipantComponent implements OnInit, OnDestroy {
  private api=inject(ApiService); private ws=inject(WsService); private zone=inject(NgZone); private cdr=inject(ChangeDetectorRef); private sub=new Subscription();
  private loadId=0;
  state?:SessionState; selected:Record<string,string>={}; error=''; loading=false;
  get q():PublicQuestion|null|undefined{return this.state?.currentQuestion}
  ngOnInit(){this.ws.connect().catch(()=>undefined); this.load(); this.sub.add(this.ws.events$.subscribe(()=>this.zone.run(()=>this.load()))); this.sub.add(interval(2000).subscribe(()=>this.load()));}
  ngOnDestroy(){this.sub.unsubscribe();}
  load(){
    const id=++this.loadId;
    this.loading=!this.state;
    this.api.state().pipe(catchError(()=>this.api.publicState())).subscribe({
      next:s=>this.zone.run(()=>{
        if(id!==this.loadId) return;
        const changed=s.currentQuestion?.number!==this.state?.currentQuestion?.number;
        this.state={...s, answered: changed ? s.answered : (s.answered || this.state?.answered || false)};
        this.error='';
        this.loading=false;
        if(changed) this.selected={};
        this.cdr.detectChanges();
      }),
      error:e=>this.zone.run(()=>{
        if(id!==this.loadId) return;
        this.loading=false;
        this.error=e.error?.error ?? 'Teilnehmerstatus konnte nicht geladen werden.';
        this.cdr.detectChanges();
      })
    });
  }
  toggle(q:PublicQuestion,id:string,e:Event){const checked=(e.target as HTMLInputElement).checked; if(q.type==='A'){this.selected={[id]:'true'};return;} if(checked){ if(Object.keys(this.selected).length >= (q.pick??1)){(e.target as HTMLInputElement).checked=false; return;} this.selected[id]='true'; } else delete this.selected[id];}
  submit(){this.api.csrf().pipe(switchMap(()=>this.api.answer(this.selected))).subscribe({next:s=>this.zone.run(()=>{this.state=s; this.error=''; this.cdr.detectChanges();}),error:e=>this.zone.run(()=>{this.error=e.error?.error??'Antwort konnte nicht gespeichert werden'; this.cdr.detectChanges();})});}
  isCorrect(q:PublicQuestion,id:string){const c=q.revealedCorrect; return Array.isArray(c) ? c.includes(id) : false;}
  isCorrectLabel(q:PublicQuestion,id:string,label:string){const c=q.revealedCorrect; return !Array.isArray(c) && !!c && (c as Record<string,string>)[id]===label;}
}
