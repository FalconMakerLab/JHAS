import {CommonModule} from "@angular/common";
import {Component, Input, OnInit} from "@angular/core";
import {RouterLink} from "@angular/router";
import {SensorDataBucketService} from "./sensor-data-bucket.service";
import {ISensor} from "../sensor/sensor.model";
import {ISensorData, ISensorDataBucket} from "./sensor-data-bucket.model";
import {SampleListComponent} from "./sample-list.component";
import {HttpResponse} from "@angular/common/http";
import {FormControl, FormGroup, ReactiveFormsModule} from "@angular/forms";
import {IDataFilter} from "./data-filter.model";

@Component({
    selector: 'app-data',
    standalone: true,
    imports: [RouterLink, CommonModule, ReactiveFormsModule, SampleListComponent],
    templateUrl: './data.component.html',
    styleUrl: './data.component.scss'
  })
export class DataComponent implements OnInit {

  sensorDataBucket?: ISensorDataBucket[];
  sensor?: ISensor;
  filtersForm!: FormGroup;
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

  ngOnInit(): void {
    // todo validator for missing date when time was selected
    this.filtersForm = new FormGroup({
      dateFrom: new FormControl(''),
      dateTo: new FormControl(''),
      timeFrom: new FormControl(''),
      timeTo: new FormControl('')
    });
  }

  @Input()
  set sensorName(name: string) {
    this.sensor = { name };
    const filter: IDataFilter = { sensorName: name };
    this.fetchSensorData(filter);
  }

  get hasActiveFilters(): boolean {
    const v = this.filtersForm.value;
    return !!(v.dateFrom || v.dateTo || v.timeFrom || v.timeTo);
  }

  filterData(): void {
    const filter = this.createFromFiltersForm();
    filter.sensorName = this.sensor?.name || '';
    this.fetchSensorData(filter);
  }

  clearFilters(): void {
    this.filtersForm.patchValue({
      dateFrom: '',
      timeFrom: '',
      dateTo: '',
      timeTo: ''
    });
    this.filterData();
  }

  private createFromFiltersForm(): IDataFilter {
    const dateFrom = this.filtersForm.get('dateFrom')?.value || null;
    const timeFrom = this.filtersForm.get('timeFrom')?.value || null;

    const dateTo = this.filtersForm.get('dateTo')?.value || null;
    const timeTo = this.filtersForm.get('timeTo')?.value || null;

    let dateTimeFrom: string | undefined = undefined;
    if (dateFrom !== null) {
      const localDateTimeFrom = new Date(`${dateFrom}T${timeFrom || '00:00'}`);
      dateTimeFrom = localDateTimeFrom.toISOString();
    }

    let dateTimeTo: string | undefined = undefined;
    if (dateTo !== null) {
      const localDateTimeTo = new Date(`${dateTo}T${timeTo || '00:00'}`);
      dateTimeTo = localDateTimeTo.toISOString();
    }

    return {
      dateFrom: dateTimeFrom,
      dateTo: dateTimeTo
    };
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
