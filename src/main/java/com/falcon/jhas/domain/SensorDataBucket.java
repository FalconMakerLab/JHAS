package com.falcon.jhas.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Id will be provided by MongoDB _id mechanism.
 */
@Document("sensor_data_bucket")
public class SensorDataBucket {

    @Id
    private String id;

    @DocumentReference
    private Sensor sensor;

    @DocumentReference
    private UnitOfMeasure unitOfMeasure;

    private Instant startDate;

    private Instant endDate;

    private Integer transactionsCount;

    private BigDecimal summarizedValue;

    private List<SensorData> sensorDataList;

    public Sensor getSensor() {
        return sensor;
    }

    public UnitOfMeasure getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }

    public Integer getTransactionsCount() {
        return transactionsCount;
    }

    public BigDecimal getSummarizedValue() {
        return summarizedValue;
    }

    public List<SensorData> getSensorDataList() {
        return sensorDataList;
    }

    public String getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SensorDataBucket that = (SensorDataBucket) o;
        return Objects.equals(id, that.id) && Objects.equals(sensor, that.sensor) && Objects.equals(unitOfMeasure, that.unitOfMeasure) && Objects.equals(startDate, that.startDate) && Objects.equals(endDate, that.endDate) && Objects.equals(transactionsCount, that.transactionsCount) && Objects.equals(summarizedValue, that.summarizedValue) && Objects.equals(sensorDataList, that.sensorDataList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sensor, unitOfMeasure, startDate, endDate, transactionsCount, summarizedValue, sensorDataList);
    }

    @Override
    public String toString() {
        return "SensorDataBucket{" +
                "id='" + id + '\'' +
                ", sensor=" + sensor +
                ", unitOfMeasure=" + unitOfMeasure +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", transactionsCount=" + transactionsCount +
                ", summarizedValue=" + summarizedValue +
                ", sensorDataList=" + sensorDataList +
                '}';
    }
}
