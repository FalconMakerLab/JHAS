import {ComponentFixture, TestBed} from '@angular/core/testing';
import {HttpResponse} from '@angular/common/http';
import {ActivatedRoute, Router} from '@angular/router';
import {of, throwError} from 'rxjs';

import {SensorComponent} from './sensor.component';
import {SensorService} from './sensor.service';
import {ModalService} from '../../core/modal/modal.service';
import {SensorActionService} from '../action/sensor-action.service';
import {ActionExecutionService} from '../action/action-execution.service';
import {ToastService} from '../../core/toast/toast.service';
import {ISensor, SensorType} from './sensor.model';
import {IAction} from '../action/sensor-action.model';

describe('SensorComponent', () => {
  let component: SensorComponent;
  let fixture: ComponentFixture<SensorComponent>;
  let sensorServiceSpy: jasmine.SpyObj<SensorService>;
  let modalServiceSpy: jasmine.SpyObj<ModalService>;
  let routerSpy: jasmine.SpyObj<Router>;
  let sensorActionServiceSpy: jasmine.SpyObj<SensorActionService>;
  let activatedRouteStub: any;

  const firstSensor: ISensor = {
    name: 'Living Room Temp',
    description: 'Temperature sensor',
    sensorType: SensorType.READ,
    lastData: '22.4 C'
  };

  const secondSensor: ISensor = {
    name: 'Garage Door',
    description: 'Door controller',
    sensorType: SensorType.ACTION
  };

  const mockSensors: ISensor[] = [firstSensor, secondSensor];

  beforeEach(async () => {
    sensorServiceSpy = jasmine.createSpyObj('SensorService', [
      'getSensors',
      'passSensorForUpdate',
      'deleteSensor'
    ]);
    modalServiceSpy = jasmine.createSpyObj('ModalService', ['open']);
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);
    sensorActionServiceSpy = jasmine.createSpyObj('SensorActionService', ['executeAction']);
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

    sensorServiceSpy.getSensors.and.returnValue(of(new HttpResponse({body: mockSensors})));
    modalServiceSpy.open.and.returnValue(of('close'));

    await TestBed.configureTestingModule({
      imports: [SensorComponent],
      providers: [
        {provide: SensorService, useValue: sensorServiceSpy},
        {provide: ModalService, useValue: modalServiceSpy},
        {provide: Router, useValue: routerSpy},
        {provide: SensorActionService, useValue: sensorActionServiceSpy},
        {provide: ActivatedRoute, useValue: activatedRouteStub}
      ]
    }).compileComponents();

    TestBed.overrideComponent(SensorComponent, {
      set: {
        providers: [
          {provide: ModalService, useValue: modalServiceSpy}
        ]
      }
    });

    fixture = TestBed.createComponent(SensorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create the component', () => {
    expect(component).toBeTruthy();
  });

  it('should load sensors on init', () => {
    expect(sensorServiceSpy.getSensors).toHaveBeenCalledWith({page: 0, size: 20});
    expect(component.filteredSensors()).toEqual(mockSensors);
  });

  it('places cards side by side in a wide container', () => {
    const host: HTMLElement = fixture.nativeElement;
    const [first, second] = Array.from(host.querySelectorAll('article'));
    host.style.width = '960px';
    expect(first.offsetTop).toBe(second.offsetTop);
    expect(second.offsetLeft).toBeGreaterThan(first.offsetLeft);
  });

  it('stacks cards without overflow in a narrow container', () => {
    const host: HTMLElement = fixture.nativeElement;
    const [first, second] = Array.from(host.querySelectorAll('article'));
    host.style.width = '280px';
    expect(second.offsetTop).toBeGreaterThan(first.offsetTop);
    expect(second.offsetLeft).toBe(first.offsetLeft);
    expect(first.scrollWidth).toBeLessThanOrEqual(first.clientWidth);
  });

  it('opens the correct history from the filtered cards', () => {
    const host: HTMLElement = fixture.nativeElement;
    const search = host.querySelector('input')!;
    search.value = 'garage';
    search.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    expect(host.querySelectorAll('article').length).toBe(1);
    host.querySelector<HTMLButtonElement>('.history')!.click();
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/data', secondSensor.name]);
  });

  it('should filter sensors by name and description', () => {
    component.searchTerm.set('door');

    expect(component.filteredSensors()).toEqual([secondSensor]);

    component.searchTerm.set('temperature');

    expect(component.filteredSensors()).toEqual([firstSensor]);
  });

  it('should pass sensor for update and navigate to edit form', () => {
    component.updateSensor(firstSensor);

    expect(sensorServiceSpy.passSensorForUpdate).toHaveBeenCalledWith(firstSensor);
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/sensor-form/edit', firstSensor.name]);
  });

  it('should navigate to sensor history', () => {
    component.showSensorData(firstSensor);

    expect(routerSpy.navigate).toHaveBeenCalledWith(['/data', firstSensor.name]);
  });

  it('should delete sensor after confirmation and reload the list', () => {
    sensorServiceSpy.deleteSensor.and.returnValue(of(new HttpResponse<void>({status: 200})));
    modalServiceSpy.open.and.returnValue(of('confirm'));

    component.confirmDeleteSensor(firstSensor);

    expect(modalServiceSpy.open).toHaveBeenCalledWith(component.deleteConfirmTemplate, jasmine.objectContaining({
      title: 'Delete Sensor',
      context: {sensor: firstSensor}
    }));
    expect(sensorServiceSpy.deleteSensor).toHaveBeenCalledWith(firstSensor.name);
    expect(sensorServiceSpy.getSensors).toHaveBeenCalledTimes(2);
  });

  it('should not delete sensor when confirmation is cancelled', () => {
    modalServiceSpy.open.and.returnValue(of('cancel'));

    component.confirmDeleteSensor(firstSensor);

    expect(sensorServiceSpy.deleteSensor).not.toHaveBeenCalled();
    expect(sensorServiceSpy.getSensors).toHaveBeenCalledTimes(1);
  });

  it('shows a notification and lets the user reopen the result without repeating an action', () => {
    const action: IAction = {id: 'action-1', sensorName: firstSensor.name, action: 'Open'};
    const responseBody = {temperature: 0, humidity: 61};
    sensorServiceSpy.getSensors.and.returnValue(of(new HttpResponse({
      body: [{...firstSensor, sensorActions: [action]}]
    })));
    component.loadSensors();
    fixture.detectChanges();
    sensorActionServiceSpy.executeAction.and.returnValue(of(new HttpResponse({body: responseBody})));

    fixture.nativeElement.querySelector('.trigger button').click();
    fixture.detectChanges();

    const execution = TestBed.inject(ActionExecutionService);
    const notifications = TestBed.inject(ToastService);
    const toast = notifications.toasts()[0];
    expect(toast.rows).toEqual([{label: 'temperature', value: '0'}, {label: 'humidity', value: '61'}]);
    expect(modalServiceSpy.open).not.toHaveBeenCalled();
    expect(execution.selected()).toBeNull();
    notifications.dismiss(toast);
    fixture.nativeElement.querySelector('app-last-response button').click();
    expect<unknown>(execution.selected()?.body).toEqual(responseBody);
    expect(sensorActionServiceSpy.executeAction).toHaveBeenCalledOnceWith(action.id);
  });

  it('reports the HTTP status and message without exposing the full error object', () => {
    const action: IAction = {id: 'action-2', sensorName: firstSensor.name, action: 'Close'};
    const errorResponse = {status: 500, error: {message: 'Server Error'}, url: 'internal'};
    sensorActionServiceSpy.executeAction.and.returnValue(throwError(() => errorResponse));

    component.onActionClick(action);

    expect(sensorActionServiceSpy.executeAction).toHaveBeenCalledWith(action.id);
    const toast = TestBed.inject(ToastService).toasts()[0];
    expect(toast.error).toBeTrue();
    expect(modalServiceSpy.open).not.toHaveBeenCalled();
    toast.details();
    expect<unknown>(TestBed.inject(ActionExecutionService).selected()?.body).toEqual({message: 'Server Error', status: 500});
  });

  it('should return unknown status when lastSeen is missing', () => {
    expect(component.getSensorStatus({name: 'No Signal'})).toBe('unknown');
  });

  it('should return online status when sensor was seen within five minutes', () => {
    jasmine.clock().install();
    jasmine.clock().mockDate(new Date('2026-04-12T12:00:00Z'));

    expect(component.getSensorStatus({
      name: 'Online Sensor',
      lastSeen: new Date('2026-04-12T11:57:00Z')
    })).toBe('online');

    jasmine.clock().uninstall();
  });

  it('should return offline status when sensor was seen more than five minutes ago', () => {
    jasmine.clock().install();
    jasmine.clock().mockDate(new Date('2026-04-12T12:00:00Z'));

    expect(component.getSensorStatus({
      name: 'Offline Sensor',
      lastSeen: new Date('2026-04-12T11:54:00Z')
    })).toBe('offline');

    jasmine.clock().uninstall();
  });
});
