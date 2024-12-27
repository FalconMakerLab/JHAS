export interface ISensorDataBucket {
    id?: string;
    sensorName?: string;
    unitOfMeasureName?: string;
    unitOfMeasureShortcut?: string;
    startDate?: Date;
    endDate?: Date;
    transactionsCount?: number;
    summarizedValue?: number;
    averageOfReadings?: number;
}