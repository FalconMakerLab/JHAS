package com.falcon.jhas.domain;

import com.falcon.jhas.domain.enumeration.SensorType;
import com.falcon.jhas.dto.SensorForSaveDTO;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Objects;

@Document("sensor")
public class Sensor {
    @Id
    private String name;

    private String description;

    private Instant creationDate;

    private Instant lastSeen;

    private String lastData;

    private String uomForLastData;

    private SensorType sensorType;

    public Sensor() {
    }

    private Sensor(String name, String description, SensorType sensorType) {
        this.name = name;
        this.description = description;
        this.sensorType = sensorType;
    }

    private Sensor(String name) {
        this.name = name;
    }

    protected Sensor(String name, String description, Instant creationDate, Instant lastSeen, SensorType sensorType) {
        this.name = name;
        this.description = description;
        this.creationDate = creationDate;
        this.lastSeen = lastSeen;
        this.sensorType = sensorType;
    }

    public static Sensor create(String name, String description, SensorType sensorType) {
        return new Sensor(name, description, sensorType);
    }

    public static Sensor create(String name) {
        return new Sensor(name);
    }

    public static Sensor from(SensorForSaveDTO sensorDTO) {
        return new Sensor(sensorDTO.name(), sensorDTO.description(), sensorDTO.sensorType());
    }

    public static Sensor createUpdated(SensorForSaveDTO forSave, Sensor old) {
        return new Sensor(old.getName(), forSave.description(), old.getCreationDate(), old.getLastSeen(), forSave.sensorType());
    }

    public static Sensor copy(Sensor old) {
        return new Sensor(old.name, old.description, old.creationDate, old.lastSeen, old.sensorType);
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreationDate() {
        return creationDate;
    }

    public Instant getLastSeen() {
        return lastSeen;
    }

    public String getLastData() {
        return lastData;
    }

    public SensorType getSensorType() {
        return sensorType;
    }

    public void setCreationDate(Instant creationDate) {
        this.creationDate = creationDate;
    }

    public void setLastSeen(Instant lastSeen) {
        this.lastSeen = lastSeen;
    }

    public void setLastData(String lastData) {
        this.lastData = lastData;
    }

    public String getUomForLastData() {
        return uomForLastData;
    }

    public void setUomForLastData(String uomForLastData) {
        this.uomForLastData = uomForLastData;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sensor sensor = (Sensor) o;
        return Objects.equals(name, sensor.name) && Objects.equals(description, sensor.description) && Objects.equals(creationDate, sensor.creationDate) && Objects.equals(lastSeen, sensor.lastSeen) && Objects.equals(lastData, sensor.lastData) && Objects.equals(uomForLastData, sensor.uomForLastData) && sensorType == sensor.sensorType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, creationDate, lastSeen, lastData, uomForLastData, sensorType);
    }

    @Override
    public String toString() {
        return "Sensor{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", creationDate=" + creationDate +
                ", lastSeen=" + lastSeen +
                ", lastData='" + lastData + '\'' +
                ", uomForLastData='" + uomForLastData + '\'' +
                ", sensorType=" + sensorType +
                '}';
    }
}
