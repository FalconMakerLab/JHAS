import {Component, inject, Input, OnDestroy, OnInit} from '@angular/core';
import {Toast, ToastService} from './toast.service';

@Component({
  selector: 'app-toast',
  standalone: true,
  templateUrl: './toast.component.html',
  styleUrl: './toast.component.scss'
})
export class ToastComponent implements OnInit, OnDestroy {
  @Input({required: true}) toast!: Toast;
  private readonly notifications = inject(ToastService);
  private timer?: ReturnType<typeof setTimeout>;
  private remaining = 0;
  private started = 0;
  duration = 0;
  hovered = false;
  focused = false;

  ngOnInit(): void {
    this.duration = this.remaining = this.toast.error ? 9000 : 5000;
    this.updateTimer();
  }

  updateTimer(): void {
    if (this.hovered || this.focused) {
      if (this.timer !== undefined) {
        clearTimeout(this.timer);
        this.timer = undefined;
        this.remaining -= Date.now() - this.started;
      }
    } else if (this.timer === undefined) {
      this.started = Date.now();
      this.timer = setTimeout(() => this.dismiss(), this.remaining);
    }
  }

  dismiss(): void {
    this.notifications.dismiss(this.toast);
  }

  ngOnDestroy(): void {
    clearTimeout(this.timer);
  }
}
