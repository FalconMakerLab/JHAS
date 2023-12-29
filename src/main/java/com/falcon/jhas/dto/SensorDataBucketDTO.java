package com.falcon.jhas.dto;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.domain.SensorData;
import com.falcon.jhas.domain.SensorDataBucket;
import com.falcon.jhas.domain.UnitOfMeasure;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record SensorDataBucketDTO(
        String id, String sensorName, String unitOfMeasureName, String unitOfMeasureShortcut, Instant startDate,
        Instant endDate, Integer transactionsCount, BigDecimal summarizedValue, List<SensorData> sensorDataList
) {

    public static SensorDataBucketDTO from(SensorDataBucket sensorDataBucket) {
        UnitOfMeasure uom = sensorDataBucket.getUnitOfMeasure();
        Sensor sensor = sensorDataBucket.getSensor();
        return new SensorDataBucketDTO(
                sensorDataBucket.getId(), sensor.getName(), uom.getName(), uom.getShortcut(),
                sensorDataBucket.getStartDate(), sensorDataBucket.getEndDate(), sensorDataBucket.getTransactionsCount(),
                sensorDataBucket.getSummarizedValue(), sensorDataBucket.getSensorDataList()
        );
    }
}
