import {AfterViewInit, Component, ElementRef, EventEmitter, Input, Output, ViewChild} from '@angular/core';
import {ISensorData} from './sensor-data-bucket.model';
import {displayUnit, displayValue, readingDateLabel} from './reading-format';

@Component({
  selector: 'app-reading-banner',
  standalone: true,
  templateUrl: './reading-banner.component.html',
  styleUrl: './reading-banner.component.scss'
})
export class ReadingBannerComponent implements AfterViewInit {
  @Input({required: true}) reading!: ISensorData;
  @Input({required: true}) sensorName!: string;
  @Input() unit?: string;
  @Output() closed = new EventEmitter<void>();
  @ViewChild('dialog') private dialog!: ElementRef<HTMLDialogElement>;

  readonly displayUnit = displayUnit;
  readonly displayValue = displayValue;
  readonly readingDateLabel = readingDateLabel;

  ngAfterViewInit(): void {
    this.dialog.nativeElement.showModal();
  }
}
