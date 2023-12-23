package com.falcon.jhas.domain;

import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataSheetDTO;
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

    public SensorDataBucket() {
    }

    private SensorDataBucket(String sensorName, String unitName, Instant startDate, Instant endDate,
                            Integer transactionsCount, BigDecimal summarizedValue, List<SensorData> sensorDataList) {
        this.sensor = Sensor.create(sensorName);
        this.unitOfMeasure = UnitOfMeasure.create(unitName);
        this.startDate = startDate;
        this.endDate = endDate;
        this.transactionsCount = transactionsCount;
        this.summarizedValue = summarizedValue;
        this.sensorDataList = sensorDataList;
    }

    private SensorDataBucket(String id, Sensor sensor, UnitOfMeasure unitOfMeasure, Instant startDate, Instant endDate,
                            Integer transactionsCount, BigDecimal summarizedValue, List<SensorData> sensorDataList) {
        this.id = id;
        this.sensor = sensor;
        this.unitOfMeasure = unitOfMeasure;
        this.startDate = startDate;
        this.endDate = endDate;
        this.transactionsCount = transactionsCount;
        this.summarizedValue = summarizedValue;
        this.sensorDataList = sensorDataList;
    }

    public static SensorDataBucket createNew(DataFromSensorDTO dataFromSensor, SensorDataSheetDTO sensorDataSheetDTO) {
        return new SensorDataBucket(
                dataFromSensor.sensorId(), dataFromSensor.unitOfMeasureId(), sensorDataSheetDTO.boundary().startDate(),
                sensorDataSheetDTO.boundary().endDate(), sensorDataSheetDTO.transactionsCount(),
                sensorDataSheetDTO.summarizedValue(), sensorDataSheetDTO.sensorDataList()
        );
    }

    public static SensorDataBucket update(SensorDataBucket old, SensorDataSheetDTO sensorDataSheet) {
        old.setTransactionsCount(sensorDataSheet.transactionsCount());
        old.setSummarizedValue(sensorDataSheet.summarizedValue());
        old.setSensorDataList(sensorDataSheet.sensorDataList());
        return old;
    }

    private void setTransactionsCount(Integer transactionsCount) {
        this.transactionsCount = transactionsCount;
    }

    private void setSummarizedValue(BigDecimal summarizedValue) {
        this.summarizedValue = summarizedValue;
    }

    private void setSensorDataList(List<SensorData> sensorDataList) {
        this.sensorDataList = sensorDataList;
    }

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
