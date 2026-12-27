import {Injectable} from "@angular/core";
import {environment} from "../../../environments/environment";
import {HttpClient, HttpResponse} from "@angular/common/http";
import {Observable} from "rxjs";
import {IAction} from "./sensor-action.model";
import {JsonValue} from "./response/action-response.model";

@Injectable({
  providedIn: 'root'
})
export class SensorActionService {

  url = `${environment.API_URL}/sensor-action`;

  constructor(protected httpClient: HttpClient) { }

  executeAction(actionId: string): Observable<HttpResponse<JsonValue>> {
    return this.httpClient.put<JsonValue>(`${this.url}/execute/${actionId}`, {}, {observe: 'response'});
  }

  getActionsBySensor(sensorName: string): Observable<HttpResponse<IAction[]>> {
    return this.httpClient.get<IAction[]>(`${this.url}/${sensorName}`, {observe: 'response'});
  }

  createAction(action: IAction): Observable<HttpResponse<IAction>> {
    return this.httpClient.post<IAction>(this.url, action, {observe: 'response'});
  }

  updateAction(action: IAction): Observable<HttpResponse<IAction>> {
    return this.httpClient.put<IAction>(this.url, action, {observe: 'response'});
  }

  deleteAction(actionId: string): Observable<HttpResponse<void>> {
    return this.httpClient.delete<void>(`${this.url}/${actionId}`, {observe: 'response'});
  }
}
