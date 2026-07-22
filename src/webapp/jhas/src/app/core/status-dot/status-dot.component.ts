import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-status-dot',
  standalone: true,
  imports: [CommonModule],
  template: `
    <span
      class="status-dot"
      [class.online]="status === 'online'"
      [class.offline]="status === 'offline'"
      [class.unknown]="status === 'unknown'"
      [attr.aria-label]="status"
      role="img"
    ></span>
  `,
  styles: [`
    .status-dot {
      display: inline-block;
      width: 8px;
      height: 8px;
      border-radius: 50%;
      margin-right: 6px;
      flex-shrink: 0;
      vertical-align: middle;
    }
    .status-dot.online {
      background-color: #38ef7d;
      box-shadow: 0 0 6px #38ef7d;
    }
    .status-dot.offline {
      background-color: #9b9b9b;
    }
    .status-dot.unknown {
      background-color: #f0a500;
    }
  `]
})
export class StatusDotComponent {
  @Input() status: 'online' | 'offline' | 'unknown' = 'unknown';
}
