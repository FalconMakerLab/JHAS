package com.falcon.jhas.dto;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.domain.enumeration.SensorType;

import java.time.Instant;
import java.util.List;

public record SensorForReturnDTO(String name, String description, Instant creationDate, Instant lastSeen,
                                 SensorType sensorType, String lastData, String uomForLastData,
                                 List<SensorActionForReturnDTO> sensorActions) implements BaseSensorDTO {
    public static SensorForReturnDTO from(Sensor sensor) {
        return new SensorForReturnDTO(sensor.getName(), sensor.getDescription(), sensor.getCreationDate(),
                sensor.getLastSeen(), sensor.getSensorType(), sensor.getLastData(), sensor.getUomForLastData(),
                null);
    }

    public static SensorForReturnDTO from(Sensor sensor, List<SensorActionForReturnDTO> sensorActions) {
        return new SensorForReturnDTO(sensor.getName(), sensor.getDescription(), sensor.getCreationDate(),
                sensor.getLastSeen(), sensor.getSensorType(), sensor.getLastData(), sensor.getUomForLastData(),
                sensorActions);
    }

    public static SensorForReturnDTO from(SensorForReturnDTO sensor, List<SensorActionForReturnDTO> sensorActions) {
        return new SensorForReturnDTO(
                sensor.name(), sensor.description(), sensor.creationDate(), sensor.lastSeen(),
                sensor.sensorType(), sensor.lastData(), sensor.uomForLastData(), sensorActions
        );
    }
}
