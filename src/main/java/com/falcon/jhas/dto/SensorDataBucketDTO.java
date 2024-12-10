package com.falcon.jhas.dto;

import com.falcon.jhas.domain.SensorData;
import com.falcon.jhas.domain.SensorDataBucket;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record SensorDataBucketDTO(
        String id, String sensorName, String unitOfMeasureName, String unitOfMeasureShortcut, Instant startDate,
        Instant endDate, Integer transactionsCount, BigDecimal summarizedValue, BigDecimal averageOfReadings,
        List<SensorData> sensorDataList
) {

    public static SensorDataBucketDTO from(SensorDataBucket sensorDataBucket) {
        return new SensorDataBucketDTO(
                sensorDataBucket.getId(), sensorDataBucket.getSensorName(), sensorDataBucket.getUnitOfMeasureName(),
                sensorDataBucket.getUnitOfMeasureShortcut(), sensorDataBucket.getStartDate(),
                sensorDataBucket.getEndDate(), sensorDataBucket.getTransactionsCount(),
                sensorDataBucket.getSummarizedValue(), sensorDataBucket.getAverageOfReadings(),
                sensorDataBucket.getSensorDataList()
        );
    }
}
