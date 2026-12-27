import {Component, computed, input, output, signal} from '@angular/core';
import {ModalComponent} from '../../../core/modal/modal.component';
import {ActionResponse} from './action-response.model';

@Component({
  selector: 'app-action-response',
  standalone: true,
  imports: [ModalComponent],
  templateUrl: './action-response.component.html',
  styleUrl: './action-response.component.scss'
})
export class ActionResponseComponent {
  readonly response = input.required<ActionResponse>();
  readonly closed = output<void>();
  readonly raw = signal(false);
  readonly json = computed(() => JSON.stringify(this.response().body, null, 2));
  readonly copyStatus = signal('');

  async copy(): Promise<void> {
    try {
      await navigator.clipboard.writeText(this.json());
      this.copyStatus.set('Copied');
    } catch {
      this.raw.set(true);
      this.copyStatus.set('Select JSON to copy');
    }
  }
}
