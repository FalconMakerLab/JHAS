import {Routes} from '@angular/router';
import {HomeComponent} from './core/home/home.component';
import {DataComponent} from './content/data/data.component';
import {ActionComponent} from './content/action/action.component';
import {SensorComponent} from './content/sensor/sensor.component';
import {SensorFormComponent} from './content/sensor/form/sensor-form.component';

export const routes: Routes = [
  {
    path: '',
    component: HomeComponent,
    title: 'Home'
  },
  {
    path: 'data',
    component: DataComponent,
    title: 'Data'
  },
  {
    path: 'data/:sensorName',
    component: DataComponent,
    title: 'Data'
  },
  {
    path: 'action',
    component: ActionComponent,
    title: 'Action'
  },
  {
    path: 'sensor',
    component: SensorComponent,
    title: 'Sensor'
  },
  {
    path: 'sensor-form/new',
    component: SensorFormComponent,
    title: 'Sensor Form'
  },

  {
    path: 'sensor-form/edit/:sensorName',
    component: SensorFormComponent,
    title: 'Sensor Form'
  }
];
