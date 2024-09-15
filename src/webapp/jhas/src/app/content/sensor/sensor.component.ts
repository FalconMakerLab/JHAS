import { Component, OnInit, TemplateRef } from "@angular/core";
import { RouterLink, RouterOutlet } from "@angular/router";
import { SensorService } from "./sensor.service";
import { HttpResponse } from "@angular/common/http";
import { ISensor } from "./sensor.model";
import { CommonModule } from "@angular/common";
import { ModalService } from "../../core/modal/modal.service";
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from "@angular/forms";

@Component({
    selector: 'app-sensor',
    standalone: true,
    imports: [RouterOutlet, RouterLink, CommonModule, ReactiveFormsModule],
    templateUrl: './sensor.component.html',
    styleUrl: './sensor.component.scss',
    providers: [ModalService]
  })
export class SensorComponent implements OnInit {
  sensorsList: ISensor[];
  sensorFormGroup!: FormGroup;

  constructor(private sensorService: SensorService, private modalService: ModalService,
    private fb: FormBuilder
  ) {
    this.sensorsList = [];
  }

  ngOnInit(): void {
    this.sensorService.getSensors({page: 0,  size: 20})
    .subscribe((res: HttpResponse<ISensor[]>) => {
      this.sensorsList = res.body || [];
    })
  }

  createFormGroup(): void {
    this.sensorFormGroup = this.fb.group({
      name: ['', Validators.required],
      description: [''],
      type: ['', Validators.required]
    })
  }

  openForm(formTemplate: TemplateRef<any>): void {
    this.modalService.open(formTemplate).subscribe((action) => console.log(action));
  }

  onSubmiForm(): void {
    if (this.sensorFormGroup.valid) {
      console.log(this.sensorFormGroup.value);
    } else {
      console.log('Form is invalid');
    }
  }
    
}