import { Component } from "@angular/core";
import { RouterLink, RouterOutlet } from "@angular/router";

@Component({
    selector: 'app-data',
    standalone: true,
    imports: [RouterOutlet, RouterLink],
    templateUrl: './data.component.html',
    styleUrl: './data.component.scss'
  })
export class DataComponent {
    
}