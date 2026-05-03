import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { ParticipantComponent } from './participant.component';

describe('ParticipantComponent selection rules', () => {
  beforeEach(() => TestBed.configureTestingModule({providers:[provideHttpClient(), provideRouter([])]}));
  it('limits checkbox selections for P questions', () => {
    const fixture = TestBed.createComponent(ParticipantComponent);
    const c = fixture.componentInstance;
    const q:any = {type:'P', pick:2};
    c.toggle(q,'a',{target:{checked:true}} as any);
    c.toggle(q,'b',{target:{checked:true}} as any);
    const e3:any = {target:{checked:true}};
    c.toggle(q,'c',e3);
    expect(Object.keys(c.selected).length).toBe(2);
    expect(e3.target.checked).toBeFalse();
  });
});
