import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { ApiService } from './api.service';
describe('ApiService', () => { let api:ApiService; let http:HttpTestingController; beforeEach(()=>{TestBed.configureTestingModule({providers:[ApiService, provideHttpClient(), provideHttpClientTesting()]}); api=TestBed.inject(ApiService); http=TestBed.inject(HttpTestingController);}); it('posts login credentials', ()=>{api.login('u','p').subscribe(); const req=http.expectOne('http://localhost:8080/api/auth/login'); expect(req.request.method).toBe('POST'); expect(req.request.body.username).toBe('u');}); });
