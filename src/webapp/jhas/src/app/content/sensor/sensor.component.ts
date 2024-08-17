import { Component, OnInit, TemplateRef } from "@angular/core";
import { RouterLink, RouterOutlet } from "@angular/router";
import { SensorService } from "./sensor.service";
import { HttpResponse } from "@angular/common/http";
import { ISensor } from "./sensor.model";
import { CommonModule } from "@angular/common";
import { ModalService } from "../../core/modal/modal.service";

@Component({
    selector: 'app-sensor',
    standalone: true,
    imports: [RouterOutlet, RouterLink, CommonModule],
    templateUrl: './sensor.component.html',
    styleUrl: './sensor.component.scss',
    providers: [ModalService]
  })
export class SensorComponent implements OnInit {
  sensorsList: ISensor[];

  constructor(private sensorService: SensorService, private modalService: ModalService) {
    this.sensorsList = [];
  }

  ngOnInit(): void {
    this.sensorService.getSensors({page: 0,  size: 20})
    .subscribe((res: HttpResponse<ISensor[]>) => {
      this.sensorsList = res.body || [];
    })
  }

  openForm(formTemplate: TemplateRef<any>): void {
    this.modalService.open(formTemplate).subscribe((action) => console.log(action));
  }
    
}