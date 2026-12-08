import {DatePipe} from '@angular/common';
import {Component, Input} from '@angular/core';
import {ISensorData} from './sensor-data-bucket.model';

@Component({
  selector: 'app-sample-list',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './sample-list.component.html',
  styleUrl: './sample-list.component.scss'
})
export class SampleListComponent {
  @Input({required: true}) samples!: ISensorData[];
  @Input() unit?: string;

  readonly temperature = new Intl.NumberFormat('pl-PL', {
    minimumFractionDigits: 1, maximumFractionDigits: 20
  });
  readonly number = new Intl.NumberFormat('pl-PL', {maximumFractionDigits: 20});
}
