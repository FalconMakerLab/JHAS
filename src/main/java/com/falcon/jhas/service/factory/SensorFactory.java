package com.falcon.jhas.service.factory;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.domain.enumeration.SensorType;
import com.falcon.jhas.dto.SensorForSaveDTO;

import java.time.Instant;

public final class SensorFactory {

    public static Sensor createForSave(SensorForSaveDTO dto, Instant creationDate) {
        return Sensor.builder().name(dto.name()).description(dto.description()).sensorType(dto.sensorType())
                .creationDate(creationDate).build();
    }

    /**
     * Method fill update only changeable fields: sensorType and description.
     * Other fields are always copy from database record.
     * @param forSave DTO for save passed by client.
     * @param old already persisted sensor.
     * @return new Sensor instance ready for update operation.
     */
    public static Sensor createUpdated(SensorForSaveDTO forSave, Sensor old) {
        return Sensor.builder()
                .name(old.getName()).creationDate(old.getCreationDate()).lastSeen(old.getLastSeen())
                .sensorType(forSave.sensorType()).description(forSave.description())
                .build();
    }

    /**
     * Method will instance new Sensor entity.
     * Used for tests mostly.
     */
    public static Sensor create(String name, String description, SensorType sensorType) {
        return Sensor.builder().name(name).description(description).sensorType(sensorType)
                .build();
    }

    /**
     * Method will instance new Sensor entity.
     * Used for tests mostly.
     */
    public static Sensor create(String name) {
        return Sensor.builder().name(name).build();
    }
}
