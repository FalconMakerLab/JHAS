import { HttpParams } from '@angular/common/http';

export function createHttpParams(params: any): HttpParams {
  let httpParams = new HttpParams();
  if (params) {
    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== null) {
        httpParams = httpParams.set(key, value as string);
      }
    });
  }
  return httpParams;
}