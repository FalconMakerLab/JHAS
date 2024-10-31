import { CommonModule } from "@angular/common";
import { Component, OnDestroy, OnInit } from "@angular/core";
import { RouterLink, RouterOutlet } from "@angular/router";
import { SensorDataBucketService } from "./sensor-data-bucket.service";
import { ISensor } from "../sensor/sensor.model";
import { ISensorDataBucket } from "./sensor-data-bucket.model";
import { HttpResponse } from "@angular/common/http";
import { SensorService } from "../sensor/sensor.service";
import { Subscription } from "rxjs";

@Component({
    selector: 'app-data',
    standalone: true,
    imports: [RouterOutlet, RouterLink, CommonModule],
    templateUrl: './data.component.html',
    styleUrl: './data.component.scss'
  })
export class DataComponent implements OnInit, OnDestroy {
  
  sensorDataBucket?: ISensorDataBucket[];
  sensor?: ISensor;

  sensorForDataSubscription?: Subscription;

  constructor(private bucketService: SensorDataBucketService,
    private sesnorService: SensorService
  ) {

  }
  ngOnDestroy(): void {
    if(this.sensorForDataSubscription) {
      this.sensorForDataSubscription.unsubscribe();
    }
  }
  ngOnInit(): void {
    this.observeSensorForUpdate();    
  }

  getDataForSensor(sensor: ISensor) {
    this.sensor = sensor;
    this.bucketService.getSensorDataBucket(
      {
        sensorName: sensor.name
      }
    ).subscribe((res: HttpResponse<ISensorDataBucket[]>) => {
      this.sensorDataBucket = res.body || [];
    })
  }

  // TODO move to API
  calculateValue(bucket: ISensorDataBucket): number {
    return (bucket.summarizedValue || 0) / (bucket.transactionsCount || 1);
  }

  private observeSensorForUpdate(): void {
    this.sensorForDataSubscription = this.sesnorService.sensorForData$.subscribe(sensor => {
      if (sensor) {
        this.getDataForSensor(sensor);
      }
    });
  }
}