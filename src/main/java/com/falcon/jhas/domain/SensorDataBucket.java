package com.falcon.jhas.domain;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Id will be provided by MongoDB _id mechanism.
 */
@Document("sensor_data_bucket")
public class SensorDataBucket {

    @DocumentReference
    private Sensor sensor;

    @DocumentReference
    private UnitOfMeasure unitOfMeasure;

    private Instant startDate;

    private Instant endDate;

    private Integer transactionsCount;

    private BigDecimal summarizedValue;

    private List<SensorData> sensorDataList;
}
