import { CommonModule } from "@angular/common";
import { Component } from "@angular/core";
import { RouterLink, RouterOutlet } from "@angular/router";
import { SensorDataBucketService } from "./sensor-data-bucket.service";

@Component({
    selector: 'app-data',
    standalone: true,
    imports: [RouterOutlet, RouterLink, CommonModule],
    templateUrl: './data.component.html',
    styleUrl: './data.component.scss'
  })
export class DataComponent {
    
  constructor(bucketService: SensorDataBucketService) {
    
  }
}