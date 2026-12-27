import {Injectable, signal} from '@angular/core';
import {HttpErrorResponse} from '@angular/common/http';
import {ToastService} from '../../core/toast/toast.service';
import {IAction} from './sensor-action.model';
import {SensorActionService} from './sensor-action.service';
import {ActionResponse, JsonValue} from './response/action-response.model';
import {parseReadings, previewReadings} from './response/action-response-parser';

@Injectable({providedIn: 'root'})
export class ActionExecutionService {
  private readonly results = signal(new Map<string, ActionResponse>());
  readonly selected = signal<ActionResponse | null>(null);

  constructor(private api: SensorActionService, private notifications: ToastService) {}

  lastResponse(id: string): ActionResponse | undefined {
    return this.results().get(id);
  }

  execute(action: IAction): void {
    this.api.executeAction(action.id).subscribe({
      next: response => this.publish(action, response.body, false),
      error: (error: HttpErrorResponse) => {
        const message = error.error?.message || error.statusText || 'Unable to execute action';
        this.publish(action, {
          message: error.status === 0 ? 'Unable to reach the server' : String(message),
          status: error.status ?? 0
        }, true);
      }
    });
  }

  private publish(action: IAction, body: JsonValue, error: boolean): void {
    const title = [action.sensorName, action.action].filter(Boolean).join(' · ');
    const readings = parseReadings(body);
    const response = {title, error, body, readings};
    this.results.update(results => new Map(results).set(action.id, response));

    this.notifications.show({
      title, error,
      ...previewReadings(body, readings),
      details: () => this.selected.set(response)
    });
  }
}
