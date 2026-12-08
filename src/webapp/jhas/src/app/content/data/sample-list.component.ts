import {DatePipe} from '@angular/common';
import {Component, Input} from '@angular/core';
import {ISensorData} from './sensor-data-bucket.model';
import {ReadingBannerComponent} from './reading-banner.component';
import {displayUnit, displayValue} from './reading-format';

@Component({
  selector: 'app-sample-list',
  standalone: true,
  imports: [DatePipe, ReadingBannerComponent],
  templateUrl: './sample-list.component.html',
  styleUrl: './sample-list.component.scss'
})
export class SampleListComponent {
  @Input({required: true}) samples!: ISensorData[];
  @Input() unit?: string;
  @Input({required: true}) sensorName!: string;

  selected?: ISensorData;
  readonly displayUnit = displayUnit;
  readonly displayValue = displayValue;
}
