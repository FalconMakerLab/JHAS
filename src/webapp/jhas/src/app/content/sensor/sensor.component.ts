import { Component, OnInit, TemplateRef } from "@angular/core";
import { Router, RouterLink, RouterOutlet } from "@angular/router";
import { SensorService } from "./sensor.service";
import { HttpResponse } from "@angular/common/http";
import { ISensor } from "./sensor.model";
import { CommonModule, DatePipe } from "@angular/common";
import { ModalService } from "../../core/modal/modal.service";

@Component({
    selector: 'app-sensor',
    standalone: true,
    imports: [RouterOutlet, RouterLink, CommonModule],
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
    this.router.navigate(['/sensor-form'])
  }

  showSensorData(sensor: ISensor): void {
    this.sensorService.passSensorForData(sensor);
    this.router.navigate(['/data']);
  }

}
