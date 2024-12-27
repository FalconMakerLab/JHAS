import { Injectable } from "@angular/core";
import { environment } from "../../../environments/environment";
import { HttpClient, HttpParams, HttpResponse } from "@angular/common/http";
import { Observable } from "rxjs";
import { ISensorDataBucket } from "./sensor-data-bucket.model";
import { createHttpParams } from "../../core/utils/http-utils";

@Injectable({
    providedIn: 'root'
})
export class SensorDataBucketService {
    url = `${environment.API_URL}/sensor-data-bucket`;

    constructor(protected httpClient: HttpClient) {
    }

    getSensorDataBucket(reqParams: any | undefined): Observable<HttpResponse<ISensorDataBucket[]>> {
        const httpParams: HttpParams = createHttpParams(reqParams);
        return this.httpClient.get<ISensorDataBucket[]>(this.url, {params: httpParams, observe: 'response'});
    }
}