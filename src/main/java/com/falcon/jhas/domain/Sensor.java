package com.falcon.jhas.domain;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sensor sensor = (Sensor) o;
        return Objects.equals(name, sensor.name) && Objects.equals(description, sensor.description) && Objects.equals(creationDate, sensor.creationDate) && Objects.equals(lastSeen, sensor.lastSeen);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, creationDate, lastSeen);
    }
}
