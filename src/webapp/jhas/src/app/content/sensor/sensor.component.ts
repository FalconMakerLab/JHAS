import { Component } from "@angular/core";
import { RouterLink, RouterOutlet } from "@angular/router";

@Component({
    selector: 'app-sensor',
    standalone: true,
    imports: [RouterOutlet, RouterLink],
    templateUrl: './sensor.component.html',
    styleUrl: './sensor.component.scss'
  })
export class SensorComponent {
    
}