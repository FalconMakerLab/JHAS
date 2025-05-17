import {CommonModule} from "@angular/common";
import {Component, OnDestroy, OnInit, TemplateRef, ViewChild} from "@angular/core";
import {FormControl, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {Router} from "@angular/router";
import {SensorService} from "../sensor.service";
import {ISensor, SensorType} from "../sensor.model";
import {HttpResponse} from "@angular/common/http";
import {ModalService} from "../../../core/modal/modal.service";
import {Observable, Subscription} from "rxjs";
import {SensorActionFormComponent} from "../../action/form/sensor-action-form.component";
import {IAction} from "../../action/sensor-action.model";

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
    sensorActions: IAction[] = [];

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

    createFormGroup(): void {
        this.customFormGroup = new FormGroup({
          name: new FormControl('', [Validators.required]),
          description: new FormControl(''),
          sensorType: new FormControl('')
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
        if (this.sensorActions.length == 0) {
            this.addEmptyAction();
        }
    }

    addEmptyAction() {
        this.sensorActions.push({});
    }

    observeFormUpdate(): void {
        this.sensorForUpdateSubscription = this.service.sensorForUpdate$.subscribe(sensor => {
            if (sensor) {
                this.customFormGroup.patchValue({
                    name: sensor.name,
                    description: sensor.description,
                    sensorType: sensor.sensorType
                });
                this.isUpdate = true;
                this.service.passSensorForUpdate(null);
            }
        });
    }

    onSubmiForm(): void {
        if (this.customFormGroup.valid) {
            this.dalegateSaveMethod();
        } else {
            this.openFormErrorModal();
        }
    }

    dalegateSaveMethod(): void {
        const sensorFromForm = this.createFromForm();
        let  serviceResponse$: Observable<HttpResponse<ISensor>>;
        if (this.isUpdate) {
            serviceResponse$ = this.service.updateSensor(sensorFromForm);
        } else {
            serviceResponse$ = this.service.createSensor(sensorFromForm);
        }
        this.subscribeServiceReponse(serviceResponse$);
    }

    openFormErrorModal(): void {
        this.modalService.open(this.formErrorTemplate, {size: 'md', title: 'Sensor Form', showSubmit: true})
        .subscribe();
    }

    private createFromForm(): ISensor {
        return {
            name: this.customFormGroup.get('name')?.value,
            description: this.customFormGroup.get('description')?.value,
            sensorType: this.customFormGroup.get('sensorType')?.value
        }
    }

    private subscribeServiceReponse(res$: Observable<HttpResponse<ISensor>>): void {
        res$.subscribe({
            next: () => this.router.navigate(['/sensor']),
            error: (errorResp) => {
                this.modalService.open(this.formErrorTemplate, {size: 'md', title: errorResp.error.status, showSubmit: true})
            }
        })
    }
}
