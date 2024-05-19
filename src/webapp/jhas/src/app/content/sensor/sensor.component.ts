import { Component, OnInit } from "@angular/core";
import { RouterLink, RouterOutlet } from "@angular/router";
import { SensorService } from "./sensor.service";
import { HttpResponse } from "@angular/common/http";
import { ISensor } from "./sensor.model";
import { CommonModule } from "@angular/common";
import { IPage } from "../../core/model/page-result";

@Component({
    selector: 'app-sensor',
    standalone: true,
    imports: [RouterOutlet, RouterLink, CommonModule],
    templateUrl: './sensor.component.html',
    styleUrl: './sensor.component.scss'
  })
export class SensorComponent implements OnInit {
  sensorsList: ISensor[];

  constructor(private sensorService: SensorService) {
    this.sensorsList = [];
  }

  ngOnInit(): void {
    this.sensorService.getSensors({page: 0,  size: 20})
    .subscribe((res: HttpResponse<IPage>) => {
      this.sensorsList = res.body?.content || [];
    })
  }
    
}