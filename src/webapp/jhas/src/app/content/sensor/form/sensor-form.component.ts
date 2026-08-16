import {CommonModule} from "@angular/common";
import {Component, OnInit, TemplateRef, ViewChild} from "@angular/core";
import {FormArray, FormControl, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {ActivatedRoute, Router, RouterLink} from "@angular/router";
import {SensorService} from "../sensor.service";
import {ISensor, SensorType} from "../sensor.model";
import {HttpResponse} from "@angular/common/http";
import {ModalService} from "../../../core/modal/modal.service";
import {Observable} from "rxjs";
import {SensorActionFormComponent} from "../../action/form/sensor-action-form.component";
import {SensorActionService} from "../../action/sensor-action.service";

@Component({
  selector: 'sensor-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, SensorActionFormComponent, RouterLink],
  templateUrl: './sensor-form.component.html',
  styleUrl: './sensor-form.component.scss',
  providers: [ModalService]
})
export class SensorFormComponent implements OnInit {
  @ViewChild('formErrorTemplate') formErrorTemplate!: TemplateRef<any>;
  @ViewChild('deleteActionConfirmationTemplate') deleteActionConfirmationTemplate!: TemplateRef<any>;
  sensorFormGroup!: FormGroup;

  isUpdate!: boolean;
  sensorType = SensorType;
  selectedSensorType: SensorType = SensorType.READ;
  sensorName?: string;

  constructor(
    private service: SensorService,
    private actionService: SensorActionService,
    private router: Router,
    private route: ActivatedRoute,
    private modalService: ModalService
  ) {
  }


  ngOnInit(): void {
    this.isUpdate = false;
    this.createFormGroup();
    this.checkRouteForSensorId();
    this.observerFormChanges();
  }

  get actionForms(): FormArray<FormGroup> {
    return this.sensorFormGroup.get('sensorActions') as FormArray<FormGroup>;
  }

  createFormGroup(): void {
    this.sensorFormGroup = new FormGroup({
      name: new FormControl('', [Validators.required]),
      description: new FormControl(''),
      sensorType: new FormControl(this.selectedSensorType),
      sensorActions: new FormArray([])
    })
  }

  observerFormChanges(): void {
    this.sensorFormGroup.get('sensorType')?.valueChanges.subscribe(value => {
      this.selectedSensorType = value;
      this.addEmptyActionFromIfNeeded();
    });
    this.sensorFormGroup.get('name')?.valueChanges.subscribe((value: string) => {
      if (this.actionForms.length > 0) {
        this.actionForms.controls.forEach(action => {
          action.patchValue({
            sensorName: value
          });
        })
      }
    });
  }

  private addEmptyActionFromIfNeeded() {
    if (this.selectedSensorType == SensorType.ACTION && this.actionForms.length == 0) {
      this.addEmptyAction();
    }
  }

  addEmptyAction() {
    const actionGroup = new FormGroup({
      id: new FormControl(null),
      sensorName: new FormControl('', [Validators.required]),
      action: new FormControl('', [Validators.required]),
      query: new FormControl(''),
      headers: new FormArray([]),
      requestType: new FormControl('GET')
    });
    actionGroup.patchValue({
      sensorName: this.sensorFormGroup.get('name')?.value,
    })
    this.actionForms.push(actionGroup);
  }

  deleteAction($event: number) {
    const actionForm = this.actionForms.at($event);
    if (!actionForm) {
      return;
    }

    this.modalService.open(this.deleteActionConfirmationTemplate, {
      size: 'md',
      title: 'Delete Action',
      showSubmit: true,
      context: {action: actionForm.value}
    }).subscribe(result => {
      if (result !== 'confirm') {
        return;
      }

      const actionId = actionForm.get('id')?.value;
      if (actionId) {
        this.actionService.deleteAction(actionId)
          .subscribe(() => this.actionForms.removeAt($event));
        return;
      }

      this.actionForms.removeAt($event);
    });
  }

  checkRouteForSensorId(): void {
    this.sensorName = this.route.snapshot.paramMap.get('sensorName') ?? undefined;
    this.isUpdate = !!this.sensorName;

    if (this.isUpdate && this.sensorName) {
      this.loadSensorForUpdate(this.sensorName);
    }
  }

  loadSensorForUpdate(name: string): void {
    this.service.getByName(name).subscribe({
      next: (response: HttpResponse<ISensor>) => {
        if (response.body) {
          this.populateForm(response.body);
        }
      },
      error: (error) => {
        console.error('Error loading sensor:', error);
        this.router.navigate(['/sensor'])
      }
    });
  }

  populateForm(sensor: ISensor): void {
    this.sensorFormGroup.patchValue({
      name: sensor.name,
      description: sensor.description,
      sensorType: sensor.sensorType
    });
    this.clearActionFormsAddedOnInit();
    sensor.sensorActions?.forEach(action => {
      this.addEmptyAction();
      this.actionForms.at(-1)?.patchValue(action);
    })
  }

  /**
   * Clear action forms added on init.
   * When a component is created, action forms are added to the form.
   * The populateForm method is called in parallel with the addEmptyAction method.
   * This method will clear an empty action form if addEmptyAction is called first.
   */
  clearActionFormsAddedOnInit() {
    this.actionForms.clear();
  }


  onSubmitForm(): void {
    if (this.sensorFormGroup.valid) {
      this.delegateSaveMethod();
    } else {
      this.openFormErrorModal();
    }
  }

  delegateSaveMethod(): void {
    const sensorFromForm = this.createFromForm();
    let serviceResponse$: Observable<HttpResponse<ISensor>>;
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
      name: this.sensorFormGroup.get('name')?.value,
      description: this.sensorFormGroup.get('description')?.value,
      sensorType: this.sensorFormGroup.get('sensorType')?.value,
      sensorActions: this.sensorFormGroup.get('sensorActions')?.value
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
