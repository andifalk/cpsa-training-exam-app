import { ChangeDetectorRef, Component, NgZone, OnDestroy, OnInit, inject } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { BaseChartDirective } from 'ng2-charts';
import { ApiService } from './api.service';
import { WsService } from './ws.service';
import { Subscription, interval, switchMap } from 'rxjs';
import { AdminState, Distribution, PublicQuestion } from './models';
@Component({standalone:true, imports:[NgIf,NgFor,BaseChartDirective], templateUrl:'./admin.component.html'})
export class AdminComponent implements OnInit, OnDestroy {
  private api=inject(ApiService); private ws=inject(WsService); private zone=inject(NgZone); private cdr=inject(ChangeDetectorRef); private sub=new Subscription();
  private loadId=0;
  questions:PublicQuestion[]=[]; state?:AdminState|null; distribution?:Distribution; error='';
  chartData:any={labels:[],datasets:[{data:[],label:'Antworten'}]}; chartOptions:any={responsive:true,plugins:{legend:{display:true}}};
  get current(){const number=Number(this.state?.currentQuestionNumber); return this.questions.find(q=>q.number===number)}
  ngOnInit(){
    this.ws.connect().catch(()=>this.zone.run(()=>this.error='Live-Aktualisierung konnte nicht verbunden werden.'));
    this.api.questions().subscribe({next:q=>{this.questions=q; this.cdr.detectChanges();},error:e=>this.setError(e)});
    this.loadState();
    this.sub.add(this.ws.events$.subscribe(event=>this.zone.run(()=>{
      if(this.isAdminState(event)) this.setState(event);
      this.loadState();
    })));
    this.sub.add(interval(2000).subscribe(()=>this.loadState()));
  }
  ngOnDestroy(){this.sub.unsubscribe();}
  openFirst(){const first=this.questions[0]?.number ?? 1; this.api.csrf().pipe(switchMap(()=>this.api.open(first)),switchMap(()=>this.api.adminState())).subscribe({next:s=>this.setState(s),error:e=>this.setError(e)});}
  reset(){
    if(!window.confirm('Prüfung wirklich zurücksetzen? Alle Fragen, Antworten und der aktuelle Prüfungsstatus werden gelöscht.')) return;
    this.api.csrf().pipe(switchMap(()=>this.api.reset()),switchMap(()=>this.api.adminState())).subscribe({next:s=>this.setState(s),error:e=>this.setError(e)});
  }
  next(){this.api.csrf().pipe(switchMap(()=>this.api.next()),switchMap(()=>this.api.adminState())).subscribe({next:s=>this.setState(s),error:e=>this.setError(e)});}
  showResults(){this.api.csrf().pipe(switchMap(()=>this.api.results())).subscribe({next:d=>this.setDistribution(d),error:e=>this.setError(e)});}
  reveal(){this.api.csrf().pipe(switchMap(()=>this.api.reveal())).subscribe({next:d=>this.setDistribution(d),error:e=>this.setError(e)});}
  loadState(){const id=++this.loadId; this.api.adminState().subscribe({next:s=>{if(id===this.loadId) this.setState(s);},error:e=>this.setError(e)});}
  setState(s:AdminState){this.zone.run(()=>{
    const nextQuestionNumber=s.currentQuestionNumber == null ? null : Number(s.currentQuestionNumber);
    const questionChanged=nextQuestionNumber!==this.state?.currentQuestionNumber;
    const phaseChangedToAnswering=s.phase==='ANSWERING' && this.state?.phase!==s.phase;
    this.error='';
    this.state={...s,currentQuestionNumber:nextQuestionNumber, submitted:Number(s.submitted ?? 0), users:Number(s.users ?? 0)};
    if(questionChanged || phaseChangedToAnswering || s.phase==='IDLE' || s.phase==='FINISHED') this.distribution=undefined;
    this.cdr.detectChanges();
  });}
  setDistribution(d:Distribution){this.zone.run(()=>{this.error=''; this.distribution=d; this.chartData={labels:d.buckets.map(b=>b.label),datasets:[{data:d.buckets.map(b=>b.count),label:'Antworten'}]}; this.cdr.detectChanges();});}
  setError(e:any){this.zone.run(()=>{this.error=e.error?.error ?? 'Trainer-Aktion fehlgeschlagen. Bitte als Trainer anmelden und erneut versuchen.'; this.cdr.detectChanges();});}
  private isAdminState(value:unknown):value is AdminState{
    const state=value as Partial<AdminState>|null;
    return !!state && typeof state === 'object' && 'phase' in state && 'submitted' in state && 'users' in state;
  }
}
