import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { CsrfTokenService } from './csrf-token.service';

function cookie(name: string): string | null {
  return document.cookie.split('; ').find(v => v.startsWith(name + '='))?.split('=')[1] ?? null;
}

export const csrfInterceptor: HttpInterceptorFn = (req, next) => {
  const csrf = inject(CsrfTokenService);
  const token = csrf.get() ?? cookie('XSRF-TOKEN');
  return next(token ? req.clone({ setHeaders: { 'X-XSRF-TOKEN': decodeURIComponent(token) }, withCredentials: true }) : req.clone({ withCredentials: true }));
};
