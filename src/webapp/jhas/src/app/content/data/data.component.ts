import { CommonModule } from "@angular/common";
import { Component, Input, OnDestroy, OnInit } from "@angular/core";
import { RouterLink, RouterOutlet } from "@angular/router";
import { SensorDataBucketService } from "./sensor-data-bucket.service";
import { ISensor } from "../sensor/sensor.model";
import { ISensorDataBucket } from "./sensor-data-bucket.model";
import { HttpResponse } from "@angular/common/http";

@Component({
    selector: 'app-data',
    standalone: true,
    imports: [RouterOutlet, RouterLink, CommonModule],
    templateUrl: './data.component.html',
    styleUrl: './data.component.scss'
  })
export class DataComponent {
  
  sensorDataBucket?: ISensorDataBucket[];
  sensor?: ISensor;


  constructor(private bucketService: SensorDataBucketService  ) {

  }

  @Input()
  set sensorName(name: string) {
    this.sensor = {name: name};
    this.bucketService.getSensorDataBucket(
      {
        sensorName: this.sensor.name
      }
    ).subscribe((res: HttpResponse<ISensorDataBucket[]>) => {
      this.sensorDataBucket = res.body || [];
    })
  }

  // TODO move to API
  calculateValue(bucket: ISensorDataBucket): number {
    return (bucket.summarizedValue || 0) / (bucket.transactionsCount || 1);
  }

}