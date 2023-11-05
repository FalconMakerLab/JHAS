package com.falcon.jhas.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public class SensorData {

    private BigDecimal value;

    private Instant readingDate;

    private Instant dateOfSave;

    public BigDecimal getValue() {
        return value;
    }

    public Instant getReadingDate() {
        return readingDate;
    }

    public Instant getDateOfSave() {
        return dateOfSave;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SensorData that = (SensorData) o;
        return Objects.equals(value, that.value) && Objects.equals(readingDate, that.readingDate) && Objects.equals(dateOfSave, that.dateOfSave);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value, readingDate, dateOfSave);
    }

    @Override
    public String toString() {
        return "SensorData{" +
                "value=" + value +
                ", readingDate=" + readingDate +
                ", dateOfSave=" + dateOfSave +
                '}';
    }
}
