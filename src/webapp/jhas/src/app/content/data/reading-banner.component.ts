import {AfterViewInit, ChangeDetectorRef, Component, ElementRef, EventEmitter, Input, Output, ViewChild} from '@angular/core';
import {ISensorData} from './sensor-data-bucket.model';
import {displayUnit, displayValue, readingDateLabel} from './reading-format';
import {bannerFilename, renderPng} from './reading-export';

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
  @ViewChild('banner') private banner!: ElementRef<SVGSVGElement>;
  @ViewChild('manual') private manual!: ElementRef<HTMLTextAreaElement>;

  private draft = '';
  status = '';
  manualCopy = false;
  saving = false;

  constructor(private changes: ChangeDetectorRef) {}

  get caption(): string { return this.draft.trim() || this.sensorName; }
  get symbol(): string { return displayUnit(this.unit); }
  get value(): string { return displayValue(this.reading.value, this.unit); }
  get date(): string { return readingDateLabel(this.reading.readingDate); }
  get text(): string {
    const label = this.symbol === '°C' ? 'Temperatura: ' : '';
    return [this.caption, (label + this.value + ' ' + this.symbol).trim(), this.date].join('\n');
  }

  ngAfterViewInit(): void {
    this.dialog.nativeElement.showModal();
    this.fitText();
  }

  edit(name: string): void {
    this.draft = name;
    this.status = '';
    this.manualCopy = false;
    this.changes.detectChanges();
    this.fitText();
  }

  private fitText(): void {
    // Measure after rendering so long captions and values fit the same SVG used for export.
    this.banner.nativeElement.querySelectorAll('text').forEach(line => {
      line.style.removeProperty('font-size');
      const width = line.getComputedTextLength();
      if (width > 840) {
        line.style.fontSize = (Number(line.getAttribute('font-size')) * 840 / width) + 'px';
      }
    });
  }

  async copy(): Promise<void> {
    this.manualCopy = false;
    try {
      await navigator.clipboard.writeText(this.text);
      this.status = 'Skopiowano tekst.';
    } catch {
      this.status = 'Skopiuj zaznaczony tekst ręcznie (Ctrl+C lub polecenie Kopiuj).';
      this.manualCopy = true;
      this.changes.detectChanges();
      this.manual.nativeElement.focus();
      this.manual.nativeElement.select();
    }
  }

  async download(): Promise<void> {
    this.saving = true;
    this.status = '';
    this.manualCopy = false;
    try {
      const link = document.createElement('a');
      link.download = bannerFilename(this.caption, this.reading.readingDate);
      link.href = await renderPng(this.banner.nativeElement);
      link.click();
    } catch {
      this.status = 'Nie udało się przygotować obrazu PNG. Spróbuj ponownie.';
    } finally {
      this.saving = false;
    }
  }
}
