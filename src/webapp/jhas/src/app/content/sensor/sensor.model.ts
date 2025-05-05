export interface ISensor {
    name?: string;
    description?: string
    lastSeen?: Date,
    sensorType?: string,
    lastData?: string
}

export enum SensorType {
    READ = 'READ',
    ACTION = 'ACTION'
}