import {Injectable, signal} from '@angular/core';

export interface Toast {
  title: string;
  error: boolean;
  rows: {label: string; value: string}[];
  more: number;
  details: () => void;
}

@Injectable({providedIn: 'root'})
export class ToastService {
  private readonly notifications = signal<Toast[]>([]);
  readonly toasts = this.notifications.asReadonly();

  show(toast: Toast): void {
    this.notifications.update(list => [toast, ...list]);
  }

  dismiss(toast: Toast): void {
    this.notifications.update(list => list.filter(item => item !== toast));
  }
}
