import {Component} from "@angular/core";

@Component({
  selector: 'app-icon-close',
  standalone: true,
  template: `
    <svg width="16" height="16" viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="2">
      <line x1="3" y1="3" x2="13" y2="13" />
      <line x1="13" y1="3" x2="3" y2="13" />
    </svg>
  `
})
export class IconCloseComponent {}
