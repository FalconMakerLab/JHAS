package com.falcon.jhas.dto;

import com.falcon.jhas.domain.Sensor;

import java.time.Instant;

public record SensorForReturnDTO(String name, String description, Instant creationDate, Instant lastSeen) {
    public static SensorForReturnDTO from(Sensor sensor) {
        return new SensorForReturnDTO(sensor.getName(), sensor.getDescription(), sensor.getCreationDate(), sensor.getLastSeen());
    }
}
