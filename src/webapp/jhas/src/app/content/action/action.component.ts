import { Component } from "@angular/core";
import { RouterLink, RouterOutlet } from "@angular/router";

@Component({
    selector: 'app-action',
    standalone: true,
    imports: [RouterOutlet, RouterLink],
    templateUrl: './action.component.html',
    styleUrl: './action.component.scss'
  })
export class ActionComponent {
    
}