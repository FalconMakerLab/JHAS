import {Component, OnInit, TemplateRef, ViewChild} from "@angular/core";
import {Router, RouterLink} from "@angular/router";
import {SensorService} from "./sensor.service";
import {HttpResponse} from "@angular/common/http";
import {ISensor} from "./sensor.model";
import {CommonModule, DatePipe} from "@angular/common";
import {ModalService} from "../../core/modal/modal.service";
import {IAction} from "../action/sensor-action.model";
import {SensorActionService} from "../action/sensor-action.service";

@Component({
    selector: 'app-sensor',
    standalone: true,
  imports: [RouterLink, CommonModule],
    templateUrl: './sensor.component.html',
    styleUrl: './sensor.component.scss',
    providers: [ModalService, DatePipe]
  })
export class SensorComponent implements OnInit {
  @ViewChild('actionResponseTemplate') actionResponseTemplate!: TemplateRef<any>;
  @ViewChild('deleteConfirmTemplate') deleteConfirmTemplate!: TemplateRef<any>;
  sensorsList: ISensor[];

  constructor(
    private sensorService: SensorService,
    private modalService: ModalService,
    private router: Router,
    private sensorActionService: SensorActionService
  ) {
    this.sensorsList = [];
  }

  ngOnInit(): void {
    this.loadSensors();
  }

  loadSensors(): void {
    this.sensorService.getSensors({page: 0, size: 20})
      .subscribe((res: HttpResponse<ISensor[]>) => {
        this.sensorsList = res.body || [];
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
    this.sensorActionService.executeAction(action.id)
      .subscribe({
        next: (res: HttpResponse<any>) => {
          this.openResponseModal('Response', res.body);
        },
        error: (err) => {
          this.openResponseModal('Error', this.mapHttpError(err));
        }
      });
  }

  private openResponseModal(title: string, response: any): void {
    this.modalService.open(this.actionResponseTemplate, {
      size: 'md',
      title,
      showSubmit: true,
      context: { response }
    });
  }

  // TODO add as a global error interpreter ?
  private mapHttpError(err: any): any {
    if (err) {
      return err;
    }

    return {
      message: 'Unexpected error',
      status: err?.status,
      statusText: err?.statusText
    };
  }
}
