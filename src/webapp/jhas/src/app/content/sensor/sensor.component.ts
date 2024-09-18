import { Component, OnInit, TemplateRef } from "@angular/core";
import { RouterLink, RouterOutlet } from "@angular/router";
import { SensorService } from "./sensor.service";
import { HttpResponse } from "@angular/common/http";
import { ISensor } from "./sensor.model";
import { CommonModule } from "@angular/common";
import { ModalService } from "../../core/modal/modal.service";
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from "@angular/forms";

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
  customFormGroup!: FormGroup;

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
    this.createFormGroup();
  }

  createFormGroup(): void {
    this.customFormGroup = new FormGroup({
      name: new FormControl('', [Validators.required]),
      description: new FormControl(''),
      type: new FormControl('')
    })
  }

  openForm(formTemplate: TemplateRef<any>): void {
    // TODO attach reactive form for submit button 
    this.modalService.open(formTemplate, {size: 'md', title: 'Sensor Form', showSubmit: false}, this.customFormGroup)
    .subscribe((action) => console.log(action));
  }

  onSubmiForm(): void {
    debugger;
    if (this.customFormGroup.valid) {
      console.log(this.customFormGroup.value);
    } else {
      console.log('Form is invalid');
    }
  }
    
}