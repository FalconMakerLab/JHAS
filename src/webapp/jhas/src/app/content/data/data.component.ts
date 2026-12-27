import {CommonModule} from "@angular/common";
import {Component, Input} from "@angular/core";
import {RouterLink} from "@angular/router";
import {SensorDataBucketService} from "./sensor-data-bucket.service";
import {ISensor} from "../sensor/sensor.model";
import {ISensorData, ISensorDataBucket} from "./sensor-data-bucket.model";
import {SampleListComponent} from "./sample-list.component";
import {HttpResponse} from "@angular/common/http";
import {DataFilterComponent} from "./data-filter.component";
import {IDataFilter} from "./data-filter.model";

@Component({
    selector: 'app-data',
    standalone: true,
    imports: [RouterLink, CommonModule, DataFilterComponent, SampleListComponent],
    templateUrl: './data.component.html',
    styleUrl: './data.component.scss'
  })
export class DataComponent {

  sensorDataBucket?: ISensorDataBucket[];
  sensor?: ISensor;
  hasActiveFilters = false;
  isLoading = false;
  readonly expandedSamples = new Map<ISensorDataBucket, ISensorData[]>();

  toggleBucket(bucket: ISensorDataBucket): void {
    if (this.expandedSamples.delete(bucket)) {
      return;
    }

    const samples = [...(bucket.sensorDataList ?? [])];
    samples.sort((a, b) => Date.parse(a.readingDate) - Date.parse(b.readingDate));
    this.expandedSamples.set(bucket, samples);
  }

  constructor(private bucketService: SensorDataBucketService) {}

  @Input()
  set sensorName(name: string) {
    this.sensor = { name };
    this.filterData({});
  }

  filterData(filter: IDataFilter): void {
    this.hasActiveFilters = !!(filter.dateFrom || filter.dateTo);
    this.fetchSensorData({...filter, sensorName: this.sensor?.name});
  }

  private fetchSensorData(filter: IDataFilter): void {
    this.expandedSamples.clear();
    this.isLoading = true;
    this.bucketService.getSensorDataBucket(filter).subscribe({
      next: (res: HttpResponse<ISensorDataBucket[]>) => {
        this.sensorDataBucket = res.body || [];
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
      }
    });
  }
}
