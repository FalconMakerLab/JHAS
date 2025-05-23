import {CommonModule} from "@angular/common";
import {Component, OnDestroy, OnInit, TemplateRef, ViewChild} from "@angular/core";
import {FormArray, FormControl, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {Router} from "@angular/router";
import {SensorService} from "../sensor.service";
import {ISensor, SensorType} from "../sensor.model";
import {HttpResponse} from "@angular/common/http";
import {ModalService} from "../../../core/modal/modal.service";
import {Observable, Subscription} from "rxjs";
import {SensorActionFormComponent} from "../../action/form/sensor-action-form.component";

@Component({
    selector: 'sensor-form',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, SensorActionFormComponent],
    templateUrl: './sensor-form.component.html',
    styleUrl: './sensor-form.component.scss',
    providers: [ModalService]
})
export class SensorFormComponent implements OnInit, OnDestroy {
    @ViewChild('formErrorTemplate') formErrorTemplate!: TemplateRef<any>;
    customFormGroup!: FormGroup;

    isUpdate!: boolean;
    sensorForUpdateSubscription?: Subscription;
    sensorType = SensorType;
    selectedSensorType: SensorType = SensorType.READ;

    constructor(
        private service: SensorService,
        private router: Router,
        private modalService: ModalService
    ){}

    ngOnDestroy(): void {
        if (this.sensorForUpdateSubscription) {
            this.sensorForUpdateSubscription.unsubscribe();
        }
    }

    ngOnInit(): void {
        this.isUpdate = false;
        this.createFormGroup();
        this.observerFormChanges();
        this.observeFormUpdate();
    }

    get actionForms(): FormArray<FormGroup> {
      return this.customFormGroup.get('sensorActions') as FormArray<FormGroup>;
    }

    // TODO handle delete action event
    createFormGroup(): void {
        this.customFormGroup = new FormGroup({
          name: new FormControl('', [Validators.required]),
          description: new FormControl(''),
          sensorType: new FormControl(''),
          sensorActions: new FormArray([])
        })
        this.customFormGroup.get('sensorType')?.setValue(this.selectedSensorType);
    }

    observerFormChanges(): void {
        this.customFormGroup.get('sensorType')?.valueChanges.subscribe(value => {
            this.selectedSensorType = value;
            this.addEmptyActionFromIfNeeded();
        });
    }

    private addEmptyActionFromIfNeeded() {
        if (this.actionForms.length == 0) {
            this.addEmptyAction();
        }
    }

    addEmptyAction() {
        const actionGroup = new FormGroup({
          id: new FormControl(''),
          sensorName: new FormControl('', [Validators.required]),
          action: new FormControl('', [Validators.required]),
          query: new FormControl(''),
          headers: new FormArray([]),
          requestType: new FormControl('')
        });
        this.actionForms.push(actionGroup);
    }

    observeFormUpdate(): void {
        this.sensorForUpdateSubscription = this.service.sensorForUpdate$.subscribe(sensor => {
            if (sensor) {
                this.customFormGroup.patchValue({
                    name: sensor.name,
                    description: sensor.description,
                    sensorType: sensor.sensorType,
                    actions: sensor.sensorActions
                });
                this.isUpdate = true;
                this.service.passSensorForUpdate(null);
            }
        });
    }

    onSubmitForm(): void {
        if (this.customFormGroup.valid) {
            this.delegateSaveMethod();
        } else {
            this.openFormErrorModal();
        }
    }

    delegateSaveMethod(): void {
        const sensorFromForm = this.createFromForm();
        let  serviceResponse$: Observable<HttpResponse<ISensor>>;
        if (this.isUpdate) {
            serviceResponse$ = this.service.updateSensor(sensorFromForm);
        } else {
            serviceResponse$ = this.service.createSensor(sensorFromForm);
        }
        this.subscribeServiceResponse(serviceResponse$);
    }

    openFormErrorModal(): void {
        this.modalService.open(this.formErrorTemplate, {size: 'md', title: 'Sensor Form', showSubmit: true})
        .subscribe();
    }

    private createFromForm(): ISensor {
        return {
            name: this.customFormGroup.get('name')?.value,
            description: this.customFormGroup.get('description')?.value,
            sensorType: this.customFormGroup.get('sensorType')?.value,
            sensorActions: this.customFormGroup.get('sensorActions')?.value
        }
    }

    private subscribeServiceResponse(res$: Observable<HttpResponse<ISensor>>): void {
        res$.subscribe({
            next: () => this.router.navigate(['/sensor']),
            error: (errorResp) => {
                this.modalService.open(this.formErrorTemplate, {size: 'md', title: errorResp.error.status, showSubmit: true})
            }
        })
    }
}
