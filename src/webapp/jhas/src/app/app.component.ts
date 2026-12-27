import { Component, inject } from '@angular/core';
import { ToastComponent } from './core/toast/toast.component';
import { ToastService } from './core/toast/toast.service';
import { ActionExecutionService } from './content/action/action-execution.service';
import { ActionResponseComponent } from './content/action/response/action-response.component';
import { RouterOutlet } from '@angular/router';
import { NavBarComponent } from './core/nav-bar/nav-bar.component';
import { FooterComponent } from './core/footer/footer.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, NavBarComponent, FooterComponent, ToastComponent, ActionResponseComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent {
  readonly notifications = inject(ToastService);
  readonly execution = inject(ActionExecutionService);
  title = 'jhas';
}
