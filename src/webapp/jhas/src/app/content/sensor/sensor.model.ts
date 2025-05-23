import {IAction} from "../action/sensor-action.model";

export interface ISensor {
    name?: string;
    description?: string
    lastSeen?: Date,
    sensorType?: string,
    lastData?: string,
    sensorActions?: IAction[]
}

export enum SensorType {
    READ = 'READ',
    ACTION = 'ACTION'
}
