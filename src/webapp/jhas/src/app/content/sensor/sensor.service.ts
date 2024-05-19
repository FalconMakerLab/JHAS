import { HttpClient, HttpParams, HttpResponse } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { IPage } from "../../core/model/page-result";

@Injectable({
    providedIn: 'root'
})
export class SensorService {
    url = 'http://localhost:8081/api/sensors';

    constructor(protected httpClient: HttpClient) {

    }

    getSensors(reqParams: any): Observable<HttpResponse<IPage>> {
        const httpParams: HttpParams = new HttpParams()
        .set('page', reqParams.page).set('size', reqParams.size);

        return this.httpClient.get<IPage>(this.url, {params: httpParams, observe: 'response' });
    }
}