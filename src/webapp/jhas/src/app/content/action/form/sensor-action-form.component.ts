import {CommonModule} from "@angular/common";
import {Component, EventEmitter, Input, OnInit, Output} from "@angular/core";
import {FormArray, FormControl, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {IconCloseComponent} from "../../../core/icons/close-icon.component";

@Component({
  selector: 'sensor-action-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, IconCloseComponent],
  templateUrl: './sensor-action-form.component.html',
  styleUrl: '../action.component.scss'
})
export class SensorActionFormComponent implements OnInit {
  /**
   * Form group created in a component or passed by parent form.
   */
  @Input() actionFormGroup!: FormGroup;
  /**
   * Index of actionFormGroup when it was passed by parent form.
   */
  @Input() index?: number;
  @Output() onActionDelete: EventEmitter<number> = new EventEmitter();
  isUpdate!: boolean;

  /**
   * Flag to check if a form was added by a parent form.
   * If true, the sensor name field will be marked as readonly,
   * because the 'disabled' method will remove the field from the form.
   */
  isFromParentForm = false;


  ngOnInit(): void {
    this.isUpdate = false;
    this.createFormGroupIfNotAddedByParentView();
  }

  createFormGroupIfNotAddedByParentView(): void {
    if (!this.actionFormGroup) {
      this.actionFormGroup = new FormGroup({
        id: new FormControl(null),
        sensorName: new FormControl('', [Validators.required]),
        action: new FormControl('', [Validators.required]),
        query: new FormControl('', [Validators.pattern(/^https?:\/\/.+/)]),
        headers: new FormArray([]),
        requestType: new FormControl('GET')
      });
      return;
    } else {
      this.isFromParentForm = true;
    }
  }

  get headers(): FormArray {
    return this.actionFormGroup.get('headers') as FormArray;
  }

  getHeaderValues(index: number): FormArray {
    return (this.headers.at(index).get('values') as FormArray);
  }

  addHeader(): void {
    this.headers.push(new FormGroup({
      name: new FormControl('', Validators.required),
      values: new FormArray([new FormControl('', Validators.required)])
    }));
  }

  removeHeader(index: number): void {
    this.headers.removeAt(index);
  }

  addHeaderValue(headerIndex: number): void {
    const values = (this.headers.at(headerIndex).get('values') as FormArray);
    values.push(new FormControl('', Validators.required));
  }

  removeHeaderValue(headerIndex: number, valueIndex: number): void {
    const values = this.headers.at(headerIndex).get('values') as FormArray;
    values.removeAt(valueIndex);
  }

  markAllAsTouched(): void {
    this.actionFormGroup.markAllAsTouched();
  }

  onSubmitForm(): void {

  }

  deleteAction() {
    if (this.index != undefined) {
      this.onActionDelete.emit(this.index);
    }
  }
}
