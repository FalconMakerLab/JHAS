import {Component, inject, Input} from '@angular/core';
import {ActionExecutionService} from '../action-execution.service';

@Component({
  selector: 'app-last-response',
  standalone: true,
  template: `
    @if (execution.lastResponse(actionId); as result) {
      <button type="button" [attr.aria-label]="'Last response for ' + result.title"
              (click)="execution.selected.set(result)">Last response</button>
    }
  `,
  styles: `
    :host { display: contents; }
    button {
      display: block;
      background: transparent;
      color: #7de8cd;
      border: 0;
      cursor: pointer;
      font: 13px system-ui, sans-serif;
      min-height: 44px;
      text-decoration: underline;
      text-underline-offset: 3px;
    }
  `
})
export class LastResponseComponent {
  @Input({required: true}) actionId!: string;
  readonly execution = inject(ActionExecutionService);
}
