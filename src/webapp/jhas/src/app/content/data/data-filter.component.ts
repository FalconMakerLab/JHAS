import {Component, EventEmitter, Output} from '@angular/core';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {FormControl, FormGroup, ReactiveFormsModule, ValidationErrors} from '@angular/forms';
import {IDataFilter} from './data-filter.model';

class DateBoundary {
  readonly date = new FormControl('', {nonNullable: true});
  readonly time = new FormControl({value: '', disabled: true}, {nonNullable: true});
  automatic = true;

  constructor(readonly label: 'From' | 'To', readonly hint: string, readonly defaultTime: string) {
    this.date.valueChanges.pipe(takeUntilDestroyed()).subscribe(date => {
      if (!date) {
        this.time.reset({value: '', disabled: true});
      } else if (this.time.disabled) {
        this.time.enable({emitEvent: false});
        this.restoreDefault();
      }
    });

    this.time.valueChanges.pipe(takeUntilDestroyed()).subscribe(time => {
      this.automatic = !time;
    });
  }

  restoreDefault(): void {
    this.automatic = true;
    this.time.setValue(this.defaultTime.slice(0, 5), {emitEvent: false});
  }

  get localDate(): Date | undefined {
    // The native editor shows minutes. Only an automatic end includes the last millisecond.
    const time = this.automatic ? this.defaultTime : this.time.value;
    return this.date.value ? new Date(`${this.date.value}T${time}`) : undefined;
  }
}

@Component({
  selector: 'app-data-filter',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './data-filter.component.html',
  styleUrl: './data-filter.component.scss'
})
export class DataFilterComponent {
  @Output() readonly applyFilter = new EventEmitter<IDataFilter>();

  readonly from = new DateBoundary('From', 'Start of day', '00:00:00.000');
  readonly to = new DateBoundary('To', 'End of day', '23:59:59.999');
  readonly boundaries = [this.from, this.to];
  readonly form = new FormGroup({
    dateFrom: this.from.date,
    timeFrom: this.from.time,
    dateTo: this.to.date,
    timeTo: this.to.time
  }, {validators: () => this.validateRange()});

  private validateRange(): ValidationErrors | null {
    const from = this.from.localDate;
    const to = this.to.localDate;
    if (Number.isNaN(from?.getTime()) || Number.isNaN(to?.getTime())) {
      return {invalidDate: true};
    }
    return from && to && from > to ? {reversedRange: true} : null;
  }

  apply(): void {
    if (this.form.invalid) return;

    this.applyFilter.emit({
      dateFrom: this.from.localDate?.toISOString(),
      dateTo: this.to.localDate?.toISOString()
    });
  }

  clear(): void {
    this.form.reset();
    this.apply();
  }
}
