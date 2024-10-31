package com.falcon.jhas.dto;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.domain.enumeration.SensorType;

import java.time.Instant;

public record SensorForReturnDTO(String name, String description, Instant creationDate, Instant lastSeen,
                                 SensorType sensorType, String lastData, String uomForLastData) {
    public static SensorForReturnDTO from(Sensor sensor) {
        return new SensorForReturnDTO(sensor.getName(), sensor.getDescription(), sensor.getCreationDate(),
                sensor.getLastSeen(), sensor.getSensorType(), sensor.getLastData(), sensor.getUomForLastData());
    }
}
