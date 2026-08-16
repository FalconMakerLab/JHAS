import {ComponentFixture, TestBed} from '@angular/core/testing';
import {SensorActionFormComponent} from './sensor-action-form.component';
import {FormArray, FormControl, FormGroup, ReactiveFormsModule} from '@angular/forms';


describe('SensorActionFormComponent', () => {
    let component: SensorActionFormComponent;
    let fixture: ComponentFixture<SensorActionFormComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [SensorActionFormComponent, ReactiveFormsModule]
        }).compileComponents();
        fixture = TestBed.createComponent(SensorActionFormComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create the component', () => {
        expect(component).toBeTruthy();
    });

    it('should initialize form with default values', () => {
        const form = component.actionFormGroup;
        expect(form).toBeTruthy();
        expect(form.contains('sensorName')).toBeTrue();
        expect(form.contains('action')).toBeTrue();
        expect(form.contains('headers')).toBeTrue();
    });

    it('should create action form with null id when parent form is not provided', () => {
        component.actionFormGroup = undefined as any;
        component.isFromParentForm = false;

        component.createFormGroupIfNotAddedByParentView();

        expect(component.isFromParentForm).toBeFalse();
        expect(component.actionFormGroup.value).toEqual({
            id: null,
            sensorName: '',
            action: '',
            query: '',
            headers: [],
            requestType: 'GET'
        });
    });

    it('should keep parent action form and mark it as parent-owned when provided', () => {
        const parentForm = new FormGroup({
            id: new FormControl('action-id'),
            sensorName: new FormControl('Temp Sensor'),
            action: new FormControl('Turn on'),
            query: new FormControl('http://localhost/device/on'),
            headers: new FormArray([]),
            requestType: new FormControl('POST')
        });
        component.actionFormGroup = parentForm;
        component.isFromParentForm = false;

        component.createFormGroupIfNotAddedByParentView();

        expect(component.actionFormGroup).toBe(parentForm);
        expect(component.isFromParentForm).toBeTrue();
    });

    it('should add a header', () => {
        component.addHeader();
        expect(component.headers.length).toBe(1);
        const header = component.headers.at(0) as any;
        expect(header.get('name')).toBeTruthy();
        expect(header.get('values')).toBeTruthy();
    });

    it('should remove a header', () => {
        component.addHeader();
        expect(component.headers.length).toBe(1);
        component.removeHeader(0);
        expect(component.headers.length).toBe(0);
    });

    it('should add value to a header', () => {
        component.addHeader();
        const valuesArray = component.getHeaderValues(0);
        const initialLength = valuesArray.length;
        component.addHeaderValue(0);
        expect(valuesArray.length).toBe(initialLength + 1);
    });

    it('getHeaderValues should return values FormArray', () => {
        component.addHeader();
        const valuesArray = component.getHeaderValues(0);
        expect(valuesArray).toBeTruthy();
        expect(valuesArray.controls.length).toBe(1);
    });

  it('should emit onActionDelete with index when index is defined', () => {
    component.index = 2;
    spyOn(component.onActionDelete, 'emit');

    component.deleteAction();

    expect(component.onActionDelete.emit).toHaveBeenCalledWith(2);
  });

  it('should emit onActionDelete if index is 0', () => {
    component.index = 0;
    spyOn(component.onActionDelete, 'emit');

    component.deleteAction();

    expect(component.onActionDelete.emit).toHaveBeenCalledWith(0);
  });

  it('should not emit onActionDelete if index is undefined', () => {
    component.index = undefined;
    spyOn(component.onActionDelete, 'emit');

    component.deleteAction();

    expect(component.onActionDelete.emit).not.toHaveBeenCalled();
  });
});
