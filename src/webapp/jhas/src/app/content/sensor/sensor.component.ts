import {Component, computed, OnInit, signal, TemplateRef, ViewChild} from "@angular/core";
import {Router, RouterLink} from "@angular/router";
import {SensorService} from "./sensor.service";
import {HttpResponse} from "@angular/common/http";
import {ISensor} from "./sensor.model";
import {CommonModule} from "@angular/common";
import {ModalService} from "../../core/modal/modal.service";
import {IAction} from "../action/sensor-action.model";
import {ActionExecutionService} from "../action/action-execution.service";
import {LastResponseComponent} from "../action/response/last-response.component";
import {RelativeTimePipe} from "../../core/utils/relative-time.pipe";
import {StatusDotComponent} from "../../core/status-dot/status-dot.component";

@Component({
    selector: 'app-sensor',
    standalone: true,
    imports: [RouterLink, CommonModule, RelativeTimePipe, StatusDotComponent, LastResponseComponent],
    templateUrl: './sensor.component.html',
    styleUrl: './sensor.component.scss',
    providers: [ModalService]
})
export class SensorComponent implements OnInit {
  @ViewChild('deleteConfirmTemplate') deleteConfirmTemplate!: TemplateRef<any>;

  private readonly _sensors = signal<ISensor[]>([]);
  readonly searchTerm = signal('');
  readonly filteredSensors = computed(() => {
    const term = this.searchTerm().toLowerCase().trim();
    return term
      ? this._sensors().filter(s =>
          s.name.toLowerCase().includes(term) ||
          (s.description ?? '').toLowerCase().includes(term)
        )
      : this._sensors();
  });

  constructor(
    private sensorService: SensorService,
    private modalService: ModalService,
    private router: Router,
    private execution: ActionExecutionService
  ) {}

  ngOnInit(): void {
    this.loadSensors();
  }

  loadSensors(): void {
    this.sensorService.getSensors({page: 0, size: 20})
      .subscribe((res: HttpResponse<ISensor[]>) => {
        this._sensors.set(res.body || []);
      });
  }

  updateSensor(sensor: ISensor): void {
    this.sensorService.passSensorForUpdate(sensor);
    this.router.navigate(['/sensor-form/edit', sensor.name]);
  }

  showSensorData(sensor: ISensor): void {
    this.router.navigate(['/data', sensor.name]);
  }

  confirmDeleteSensor(sensor: ISensor): void {
    this.modalService.open(this.deleteConfirmTemplate, {
      size: 'md',
      title: 'Delete Sensor',
      showSubmit: true,
      context: { sensor }
    }).subscribe(action => {
      if (action === 'confirm') {
        this.sensorService.deleteSensor(sensor.name)
          .subscribe(() => this.loadSensors());
      }
    });
  }

  onActionClick(action: IAction): void {
    this.execution.execute(action);
  }

  getSensorStatus(sensor: ISensor): 'online' | 'offline' | 'unknown' {
    if (!sensor.lastSeen) return 'unknown';
    const diffMs = Date.now() - new Date(sensor.lastSeen).getTime();
    return diffMs < 5 * 60 * 1000 ? 'online' : 'offline';
  }
}
