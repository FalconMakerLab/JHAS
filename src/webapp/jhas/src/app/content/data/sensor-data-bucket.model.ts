export interface ISensorData {
    value: number;
    readingDate: string;
    dateOfSave: string;
}

export interface ISensorDataBucket {
    id?: string;
    sensorName?: string;
    unitOfMeasureName?: string;
    unitOfMeasureShortcut?: string;
    startDate?: string;
    endDate?: string;
    sensorDataList?: ISensorData[];
    transactionsCount?: number;
    summarizedValue?: number;
    averageOfReadings?: number;
}
