import { CommonModule } from "@angular/common";
import { Component, OnInit, TemplateRef, ViewChild } from "@angular/core";
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from "@angular/forms";
import { Router, RouterLink, RouterOutlet } from "@angular/router";
import { SensorService } from "../sensor.service";
import { ISensor } from "../sensor.model";
import { HttpResponse } from "@angular/common/http";
import { ModalService } from "../../../core/modal/modal.service";

@Component({
    selector: 'sensor-form',
    standalone: true,
    imports: [RouterOutlet, RouterLink, CommonModule, ReactiveFormsModule],
    templateUrl: './sensor-form.component.html',
    styleUrl: './sensor-form.component.scss',
    providers: [ModalService]
})
export class SensorFormComponent implements OnInit {
    @ViewChild('formErrorTemplate') formErrorTemplate!: TemplateRef<any>;
    customFormGroup!: FormGroup;

    constructor(
        private fb: FormBuilder,
        private service: SensorService,
        private router: Router,
        private modalService: ModalService
    ){}

    ngOnInit(): void {
        this.createFormGroup();
    }

    createFormGroup(): void {
        this.customFormGroup = new FormGroup({
          name: new FormControl('', [Validators.required]),
          description: new FormControl(''),
          type: new FormControl('')
        })
    }

    onSubmiForm(): void {
        if (this.customFormGroup.valid) {
            this.saveSensorFormForm();
        } else {
            this.openFormErrorModal();
        }
    }

    saveSensorFormForm(): void {
        const sensorForSave: ISensor = {
            name: this.customFormGroup.get('name')?.value,
            description: this.customFormGroup.get('description')?.value,
            type: this.customFormGroup.get('type')?.value
        }

        this.service.createSensor(sensorForSave).subscribe(() => {
            this.router.navigate(['/sensor'])
        })
    }

    openFormErrorModal(): void {
        this.modalService.open(this.formErrorTemplate, {size: 'md', title: 'Sensor Form', showSubmit: true})
        .subscribe();
    }
}