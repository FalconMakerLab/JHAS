import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';
import {FormArray, FormControl, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {SensorActionService} from '../sensor-action.service';
import {IAction} from '../sensor-action.model';
import {SensorActionFormComponent} from '../form/sensor-action-form.component';

@Component({
  selector: 'app-action-form',
  standalone: true,
  imports: [CommonModule, RouterLink, ReactiveFormsModule, SensorActionFormComponent],
  templateUrl: './action-form.component.html',
  styleUrl: './action-form.component.scss'
})
export class ActionFormComponent implements OnInit {
  actionFormGroup!: FormGroup;
  isUpdate = false;
  actionId?: string;
  errorMessage?: string;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private actionService: SensorActionService
  ) {}

  ngOnInit(): void {
    this.createFormGroup();
    this.checkRouteForActionId();
  }

  createFormGroup(): void {
    this.actionFormGroup = new FormGroup({
      id: new FormControl(''),
      sensorName: new FormControl('', [Validators.required]),
      action: new FormControl('', [Validators.required]),
      query: new FormControl(''),
      headers: new FormArray([]),
      requestType: new FormControl('GET')
    });
  }

  checkRouteForActionId(): void {
    this.actionId = this.route.snapshot.paramMap.get('actionId') ?? undefined;
    this.isUpdate = !!this.actionId;
    if (this.isUpdate && this.actionId) {
      const state = history.state as { action?: IAction };
      if (state?.action) {
        this.populateForm(state.action);
      }
    }
  }

  populateForm(action: IAction): void {
    this.actionFormGroup.patchValue({
      id: action.id,
      sensorName: action.sensorName,
      action: action.action,
      query: action.query,
      requestType: action.requestType ?? 'GET'
    });
    const headersArray = this.actionFormGroup.get('headers') as FormArray;
    headersArray.clear();
    (action.headers ?? []).forEach(h => {
      headersArray.push(new FormGroup({
        name: new FormControl(h.name, Validators.required),
        values: new FormArray(h.values.map(v => new FormControl(v, Validators.required)))
      }));
    });
  }

  onSubmit(): void {
    if (this.actionFormGroup.invalid) {
      this.actionFormGroup.markAllAsTouched();
      return;
    }
    const action = this.actionFormGroup.value as IAction;
    const request$ = this.isUpdate
      ? this.actionService.updateAction(action)
      : this.actionService.createAction(action);

    request$.subscribe({
      next: () => this.router.navigate(['/action']),
      error: (err: any) => { this.errorMessage = err?.error?.message ?? 'An error occurred'; }
    });
  }
}
