import {Component, OnInit} from "@angular/core";
import {Router, RouterLink} from "@angular/router";
import {SensorService} from "./sensor.service";
import {HttpResponse} from "@angular/common/http";
import {ISensor} from "./sensor.model";
import {CommonModule, DatePipe} from "@angular/common";
import {ModalService} from "../../core/modal/modal.service";

@Component({
    selector: 'app-sensor',
    standalone: true,
  imports: [RouterLink, CommonModule],
    templateUrl: './sensor.component.html',
    styleUrl: './sensor.component.scss',
    providers: [ModalService, DatePipe]
  })
export class SensorComponent implements OnInit {
  sensorsList: ISensor[];

  constructor(private sensorService: SensorService, private modalService: ModalService,
    private router: Router
  ) {
    this.sensorsList = [];
  }

  ngOnInit(): void {
    this.sensorService.getSensors({page: 0,  size: 20})
    .subscribe((res: HttpResponse<ISensor[]>) => {
      this.sensorsList = res.body || [];
    })
  }

  updateSensor(sensor: ISensor): void {
    this.sensorService.passSensorForUpdate(sensor);
    this.router.navigate(['/sensor-form/edit', sensor.name]);
  }

  showSensorData(sensor: ISensor): void {
    this.router.navigate(['/data', sensor.name]);
  }

}
