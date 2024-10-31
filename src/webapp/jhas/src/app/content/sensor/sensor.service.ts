import { HttpClient, HttpParams, HttpResponse } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { BehaviorSubject, Observable } from "rxjs";
import { ISensor } from "./sensor.model";
import { environment } from "../../../environments/environment";

@Injectable({
    providedIn: 'root'
})
export class SensorService {
    url = `${environment.API_URL}/sensors`;

    private sensorForUpdateSource: BehaviorSubject<ISensor | null>;
    public sensorForUpdate$: Observable<ISensor | null>;

    private sensorForDataSource: BehaviorSubject<ISensor | null>;
    public sensorForData$: Observable<ISensor | null>;

    constructor(protected httpClient: HttpClient) {
        this.sensorForUpdateSource = new BehaviorSubject<ISensor | null>(null);
        this.sensorForUpdate$ = this.sensorForUpdateSource.asObservable();

        this.sensorForDataSource = new BehaviorSubject<ISensor | null>(null);
        this.sensorForData$ = this.sensorForDataSource.asObservable();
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

    passSensorForUpdate(sensor: ISensor | null): void {
        this.sensorForUpdateSource.next(sensor)
    }

    passSensorForData(sensor: ISensor | null): void {
        this.sensorForDataSource.next(sensor);
    }
}