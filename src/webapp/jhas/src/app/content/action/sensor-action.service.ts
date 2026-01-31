import {Injectable} from "@angular/core";
import {environment} from "../../../environments/environment";
import {HttpClient, HttpResponse} from "@angular/common/http";
import {Observable} from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class SensorActionService {

  url = `${environment.API_URL}/sensor-action`;

  constructor(protected httpClient: HttpClient) { }

  executeAction(actionId: string): Observable<HttpResponse<any>> {
    return this.httpClient.put(`${this.url}/execute/${actionId}`, {}, {observe: 'response'});
  }
}
