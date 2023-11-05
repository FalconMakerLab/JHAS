package com.falcon.jhas.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public class DataFromSensorDTO {

    private String sensorId;

    private String unitOfMeasureId;

    private Instant readingDate;

    private BigDecimal value;

    public String getSensorId() {
        return sensorId;
    }

    public String getUnitOfMeasureId() {
        return unitOfMeasureId;
    }

    public Instant getReadingDate() {
        return readingDate;
    }

    public BigDecimal getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DataFromSensorDTO that = (DataFromSensorDTO) o;
        return Objects.equals(sensorId, that.sensorId) && Objects.equals(unitOfMeasureId, that.unitOfMeasureId) && Objects.equals(readingDate, that.readingDate) && Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sensorId, unitOfMeasureId, readingDate, value);
    }

    @Override
    public String toString() {
        return "SensorDataDTO{" +
                "sensorId='" + sensorId + '\'' +
                ", unitOfMeasureId='" + unitOfMeasureId + '\'' +
                ", readingDate=" + readingDate +
                ", value=" + value +
                '}';
    }
}
