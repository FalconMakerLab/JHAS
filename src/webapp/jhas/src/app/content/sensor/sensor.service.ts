import { HttpClient, HttpParams, HttpResponse } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { ISensor } from "./sensor.model";

@Injectable({
    providedIn: 'root'
})
export class SensorService {
    url = 'http://localhost:8081/api/sensors';

    constructor(protected httpClient: HttpClient) {

    }

    getSensors(reqParams: any): Observable<HttpResponse<ISensor[]>> {
        const httpParams: HttpParams = new HttpParams()
        .set('page', reqParams.page).set('size', reqParams.size);

        return this.httpClient.get<ISensor[]>(this.url, {params: httpParams, observe: 'response' });
    }

    createSensor(sensor: ISensor): Observable<HttpResponse<ISensor>> {
        return this.httpClient.post<ISensor>(this.url, sensor, {observe: 'response'});
    }

    updateSensor(sensor: ISensor): Observable<HttpResponse<ISensor>> {
        return this.httpClient.put<ISensor>(this.url, sensor, {observe: 'response'});
    }
}