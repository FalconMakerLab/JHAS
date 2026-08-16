import {ComponentFixture, fakeAsync, TestBed, tick} from '@angular/core/testing';
import {SensorFormComponent} from './sensor-form.component';
import {FormArray, FormControl, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {ActivatedRoute, provideRouter, Router} from '@angular/router';
import {of, throwError} from 'rxjs';
import {SensorService} from '../sensor.service';
import {ModalService} from '../../../core/modal/modal.service';
import {ISensor, SensorType} from '../sensor.model';
import {HttpResponse} from '@angular/common/http';
import {SensorActionService} from '../../action/sensor-action.service';
import {RequestType} from '../../action/sensor-action.model';

describe('SensorFormComponent', () => {
  let component: SensorFormComponent;
  let fixture: ComponentFixture<SensorFormComponent>;
  let sensorServiceSpy: jasmine.SpyObj<SensorService>;
  let sensorActionServiceSpy: jasmine.SpyObj<SensorActionService>;
  let modalServiceSpy: jasmine.SpyObj<ModalService>;
  let router: Router;
  let activatedRouteStub: any;


  beforeEach(async () => {
    sensorServiceSpy = jasmine.createSpyObj('SensorService', [
      'createSensor',
      'updateSensor',
      'getByName'
    ]);
    sensorActionServiceSpy = jasmine.createSpyObj('SensorActionService', ['deleteAction']);

    modalServiceSpy = jasmine.createSpyObj('ModalService', ['open']);
    activatedRouteStub = {
      snapshot: {
        paramMap: {
          get: jasmine.createSpy('get').and.returnValue(null)
        }
      },
      params: of({}),
      queryParams: of({}),
      fragment: of(null),
      data: of({}),
      url: of([])
    };

    await TestBed.configureTestingModule({
      imports: [SensorFormComponent, ReactiveFormsModule],
      providers: [
        provideRouter([]),
        { provide: SensorService, useValue: sensorServiceSpy },
        { provide: SensorActionService, useValue: sensorActionServiceSpy },
        { provide: ModalService, useValue: modalServiceSpy },
        { provide: ActivatedRoute, useValue: activatedRouteStub }
      ]
    }).compileComponents();

    /**
     * Overrides the 'providers' section of @Component decorator.
     */
    TestBed.overrideComponent(SensorFormComponent, {
      set: {
        providers: [
          { provide: ModalService, useValue: modalServiceSpy }
        ]
      }
    });

    fixture = TestBed.createComponent(SensorFormComponent);
    component = fixture.componentInstance;
    router = TestBed.inject(Router);
    spyOn(router, 'navigate');
    fixture.detectChanges();
  });

  function addValidAction(component: SensorFormComponent) {
    const actionArray = component.sensorFormGroup.get('sensorActions') as FormArray;
    actionArray.push(new FormGroup({
      name: new FormControl('Action 1', Validators.required),
      values: new FormArray([new FormControl('v1', Validators.required)])
    }));
  }

  function addActionForm(component: SensorFormComponent, id: string | null = null) {
    const actionArray = component.sensorFormGroup.get('sensorActions') as FormArray;
    actionArray.push(new FormGroup({
      id: new FormControl(id),
      sensorName: new FormControl('Temp Sensor', Validators.required),
      action: new FormControl('Turn on', Validators.required),
      query: new FormControl('http://localhost/device/on'),
      headers: new FormArray([]),
      requestType: new FormControl('GET')
    }));
  }

  it('should create the component', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize form with default sensor type', () => {
    expect(component.sensorFormGroup.get('sensorType')?.value).toBe(SensorType.READ);
  });

  it('should add an empty action if none exist on sensorType change', () => {
    component.sensorFormGroup.get('sensorType')?.setValue(SensorType.ACTION);
    const actions =  component.sensorFormGroup.get('sensorActions') as FormArray<FormGroup>;
    expect(actions.length).toBe(1);
  });

  it('should add an empty action form with null id and current sensor name', () => {
    component.sensorFormGroup.get('name')?.setValue('Temp Sensor');

    component.addEmptyAction();

    const actions = component.sensorFormGroup.get('sensorActions') as FormArray<FormGroup>;
    expect(actions.length).toBe(1);
    expect(actions.at(0).value).toEqual({
      id: null,
      sensorName: 'Temp Sensor',
      action: '',
      query: '',
      headers: [],
      requestType: 'GET'
    });
  });

  it('should keep id null for each empty action added', () => {
    component.addEmptyAction();
    component.addEmptyAction();

    const actions = component.sensorFormGroup.get('sensorActions') as FormArray<FormGroup>;
    expect(actions.length).toBe(2);
    expect(actions.at(0).get('id')?.value).toBeNull();
    expect(actions.at(1).get('id')?.value).toBeNull();
  });

  it('should not add a new action if actions already exist', () => {
    const actions =  component.sensorFormGroup.get('sensorActions') as FormArray<FormGroup>;
    actions.push(new FormGroup({}))
    component.sensorFormGroup.get('sensorType')?.setValue(SensorType.ACTION);
    expect(actions.length).toBe(1);
  });

  it('should confirm and delete action by API when action id is present', () => {
    const actionId = '67df03bc00016839ff127c95';
    addActionForm(component, actionId);
    modalServiceSpy.open.and.returnValue(of('confirm'));
    sensorActionServiceSpy.deleteAction.and.returnValue(of(new HttpResponse<void>({status: 200})));

    component.deleteAction(0);

    expect(modalServiceSpy.open).toHaveBeenCalledWith(component.deleteActionConfirmationTemplate, jasmine.objectContaining({
      title: 'Delete Action',
      showSubmit: true
    }));
    expect(sensorActionServiceSpy.deleteAction).toHaveBeenCalledWith(actionId);
    expect(component.actionForms.length).toBe(0);
  });

  it('should confirm and remove local action without API call when action id is null', () => {
    addActionForm(component, null);
    modalServiceSpy.open.and.returnValue(of('confirm'));

    component.deleteAction(0);

    expect(modalServiceSpy.open).toHaveBeenCalled();
    expect(sensorActionServiceSpy.deleteAction).not.toHaveBeenCalled();
    expect(component.actionForms.length).toBe(0);
  });

  it('should confirm and remove local action without API call when action id is empty', () => {
    addActionForm(component, '');
    modalServiceSpy.open.and.returnValue(of('confirm'));

    component.deleteAction(0);

    expect(modalServiceSpy.open).toHaveBeenCalled();
    expect(sensorActionServiceSpy.deleteAction).not.toHaveBeenCalled();
    expect(component.actionForms.length).toBe(0);
  });

  it('should not remove action or call API when delete confirmation is cancelled', () => {
    addActionForm(component, '67df03bc00016839ff127c95');
    modalServiceSpy.open.and.returnValue(of('cancel'));

    component.deleteAction(0);

    expect(modalServiceSpy.open).toHaveBeenCalled();
    expect(sensorActionServiceSpy.deleteAction).not.toHaveBeenCalled();
    expect(component.actionForms.length).toBe(1);
  });

  it('should load sensor data into the form for update', () => {
    const mockSensor = {
      name: 'Temp Sensor',
      description: 'Test',
      sensorType: SensorType.READ
    };

    sensorServiceSpy.getByName.and.returnValue(of(new HttpResponse({ body: mockSensor, status: 200 })));
    component.loadSensorForUpdate(mockSensor.name);

    expect(component.sensorFormGroup.get('name')?.value).toBe(mockSensor.name);
    expect(component.sensorFormGroup.get('description')?.value).toBe(mockSensor.description);
    expect(component.sensorFormGroup.get('sensorType')?.value).toBe(mockSensor.sensorType);
  });

  it('should populate action forms with action ids from sensor actions', () => {
    component.populateForm({
      name: 'Temp Sensor',
      description: 'Test',
      sensorType: SensorType.ACTION,
      sensorActions: [{
        id: '67df03bc00016839ff127c95',
        sensorName: 'Temp Sensor',
        action: 'Turn on',
        query: 'http://localhost/device/on',
        headers: [],
        requestType: RequestType.GET
      }]
    });

    expect(component.actionForms.length).toBe(1);
    expect(component.actionForms.at(0).get('id')?.value).toBe('67df03bc00016839ff127c95');
  });

  it('should call createSensor on valid form and not update', () => {
    addValidAction(component);

    component.sensorFormGroup.patchValue({
      name: 'New Sensor',
      description: 'Desc',
      sensorType: SensorType.READ,
      sensorActions: []
    });

    const mockedSensor: ISensor = {
      name: 'New Sensor',
      description: 'Desc',
      sensorType: SensorType.READ
    }

    sensorServiceSpy.createSensor.and.returnValue(of(new HttpResponse({ body: mockedSensor, status: 200 })));
    component.isUpdate = false;

    component.onSubmitForm();

    expect(sensorServiceSpy.createSensor).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/sensor']);
  });

  it('should call updateSensor on valid form and isUpdate = true', () => {
   // We need to populate formArray with at least one valid action form
    addValidAction(component);

    component.sensorFormGroup.patchValue({
      name: 'Updated Sensor',
      description: 'Desc',
      sensorType: SensorType.READ
    });

    const mockedSensor: ISensor = {
      name: 'Updated Sensor',
      description: 'Desc',
      sensorType: SensorType.READ
    }

    sensorServiceSpy.updateSensor.and.returnValue(of(new HttpResponse({ body: mockedSensor, status: 200 })));
    component.isUpdate = true;

    component.onSubmitForm();

    expect(sensorServiceSpy.updateSensor).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/sensor']);
  });

  it('should show error modal on failed response', fakeAsync(() => {
    addValidAction(component);

    const errorResponse = { error: { status: 'Error 500' } };
    sensorServiceSpy.createSensor.and.returnValue(throwError(() => errorResponse));
    modalServiceSpy.open.and.returnValue(of('true'));

    component.sensorFormGroup.patchValue({
      name: 'Bad Sensor',
      description: 'Bad',
      sensorType: SensorType.READ,
    });

    component.isUpdate = false;
    component.onSubmitForm();
    tick();

    expect(modalServiceSpy.open).toHaveBeenCalled();
  }));

  it('should open error modal on invalid form submit', () => {
    addValidAction(component);

    component.sensorFormGroup.get('name')?.setValue('');
    modalServiceSpy.open.and.returnValue(of('true'));

    component.onSubmitForm();

    expect(modalServiceSpy.open).toHaveBeenCalled();
  });


});
