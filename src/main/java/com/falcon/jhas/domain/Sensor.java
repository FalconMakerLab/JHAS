package com.falcon.jhas.domain;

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

    public Sensor() {
    }

    private Sensor(String name, String description) {
        this.name = name;
        this.description = description;
    }

    private Sensor(String name) {
        this.name = name;
    }

    protected Sensor(String name, String description, Instant creationDate, Instant lastSeen) {
        this.name = name;
        this.description = description;
        this.creationDate = creationDate;
        this.lastSeen = lastSeen;
    }

    public static Sensor create(String name, String description) {
        return new Sensor(name, description);
    }

    public static Sensor create(String name) {
        return new Sensor(name);
    }

    public static Sensor from(SensorForSaveDTO sensorDTO) {
        return new Sensor(sensorDTO.name(), sensorDTO.description());
    }

    public static Sensor createUpdated(SensorForSaveDTO forSave, Sensor old) {
        return new Sensor(old.getName(), forSave.description(), old.getCreationDate(), old.getLastSeen());
    }

    public static Sensor copy(Sensor old) {
        return new Sensor(old.name, old.description, old.creationDate, old.lastSeen);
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

    public void setCreationDate(Instant creationDate) {
        this.creationDate = creationDate;
    }

    public void setLastSeen(Instant lastSeen) {
        this.lastSeen = lastSeen;
    }

    public void setLastData(String lastData) {
        this.lastData = lastData;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sensor sensor = (Sensor) o;
        return Objects.equals(name, sensor.name) && Objects.equals(description, sensor.description) && Objects.equals(creationDate, sensor.creationDate) && Objects.equals(lastSeen, sensor.lastSeen) && Objects.equals(lastData, sensor.lastData);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, creationDate, lastSeen, lastData);
    }

    @Override
    public String toString() {
        return "Sensor{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", creationDate=" + creationDate +
                ", lastSeen=" + lastSeen +
                ", lastData='" + lastData + '\'' +
                '}';
    }
}
