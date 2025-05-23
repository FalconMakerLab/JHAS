import {ComponentFixture, TestBed} from '@angular/core/testing';
import {SensorFormComponent} from './sensor-form.component';
import {ReactiveFormsModule} from '@angular/forms';
import {Router} from '@angular/router';
import {of, throwError} from 'rxjs';
import {SensorService} from '../sensor.service';
import {ModalService} from '../../../core/modal/modal.service';
import {ISensor, SensorType} from '../sensor.model';
import {HttpResponse} from '@angular/common/http';

describe('SensorFormComponent', () => {
  let component: SensorFormComponent;
  let fixture: ComponentFixture<SensorFormComponent>;
  let sensorServiceSpy: jasmine.SpyObj<SensorService>;
  let modalServiceSpy: jasmine.SpyObj<ModalService>;
  let routerSpy: jasmine.SpyObj<Router>;

  beforeEach(async () => {
    sensorServiceSpy = jasmine.createSpyObj('SensorService', [
      'createSensor',
      'updateSensor',
      'sensorForUpdate$',
      'passSensorForUpdate'
    ]);

    modalServiceSpy = jasmine.createSpyObj('ModalService', ['open']);
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    await TestBed.configureTestingModule({
      imports: [SensorFormComponent, ReactiveFormsModule],
      providers: [
        { provide: SensorService, useValue: sensorServiceSpy },
        { provide: ModalService, useValue: modalServiceSpy },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(SensorFormComponent);
    component = fixture.componentInstance;

    sensorServiceSpy.sensorForUpdate$ = of(null);
    fixture.detectChanges();
  });

  it('should create the component', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize form with default sensor type', () => {
    expect(component.customFormGroup.get('sensorType')?.value).toBe(SensorType.READ);
  });

  it('should add an empty action if none exist on sensorType change', () => {
    component.sensorActions = [];
    component.customFormGroup.get('sensorType')?.setValue(SensorType.ACTION);
    expect(component.sensorActions.length).toBe(1);
  });

  it('should not add a new action if actions already exist', () => {
    component.sensorActions = [{}];
    component.customFormGroup.get('sensorType')?.setValue(SensorType.ACTION);
    expect(component.sensorActions.length).toBe(1);
  });

  it('should patch form and set isUpdate to true when update sensor is received', () => {
    const mockSensor = {
      name: 'Temp Sensor',
      description: 'Test',
      sensorType: SensorType.READ
    };

    sensorServiceSpy.sensorForUpdate$ = of(mockSensor);
    component.observeFormUpdate();

    expect(component.customFormGroup.get('name')?.value).toBe(mockSensor.name);
    expect(component.isUpdate).toBeTrue();
    expect(sensorServiceSpy.passSensorForUpdate).toHaveBeenCalledWith(null);
  });

  it('should call createSensor on valid form and not update', () => {
    component.customFormGroup.setValue({
      name: 'New Sensor',
      description: 'Desc',
      sensorType: SensorType.READ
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
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/sensor']);
  });

  it('should call updateSensor on valid form and isUpdate = true', () => {
    component.customFormGroup.setValue({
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
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/sensor']);
  });

  it('should show error modal on failed response', () => {
    const errorResponse = { error: { status: 'Error 500' } };
    sensorServiceSpy.createSensor.and.returnValue(throwError(() => errorResponse));
    modalServiceSpy.open.and.returnValue(of('true'));

    component.customFormGroup.setValue({
      name: 'Bad Sensor',
      description: 'Bad',
      sensorType: SensorType.READ
    });

    component.isUpdate = false;
    component.onSubmitForm();

    expect(modalServiceSpy.open).toHaveBeenCalled();
  });

  it('should open error modal on invalid form submit', () => {
    component.customFormGroup.get('name')?.setValue('');
    modalServiceSpy.open.and.returnValue(of('true'));

    component.onSubmitForm();

    expect(modalServiceSpy.open).toHaveBeenCalled();
  });
});
