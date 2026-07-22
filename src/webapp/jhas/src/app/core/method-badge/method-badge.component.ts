import {Component, Input} from '@angular/core';
import {CommonModule} from '@angular/common';

@Component({
  selector: 'app-method-badge',
  standalone: true,
  imports: [CommonModule],
  template: `<span class="method-badge" [class]="method.toLowerCase()">{{ method }}</span>`,
  styles: [`
    .method-badge {
      display: inline-block;
      padding: 2px 7px;
      border-radius: 4px;
      font-size: 11px;
      font-weight: 700;
      letter-spacing: 0.5px;
      font-family: 'JetBrains Mono', 'Fira Code', monospace;
      white-space: nowrap;
    }
    .get    { background: rgba(17,153,142,0.15); color: #11998e; border: 1px solid #11998e; }
    .post   { background: rgba(56,239,125,0.15); color: #38ef7d; border: 1px solid #38ef7d; }
    .put    { background: rgba(240,165,0,0.15);  color: #f0a500; border: 1px solid #f0a500; }
    .delete { background: rgba(239,71,101,0.15); color: #EF4765; border: 1px solid #EF4765; }
  `]
})
export class MethodBadgeComponent {
  @Input() method: string = 'GET';
}
