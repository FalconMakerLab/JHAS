package com.falcon.jhas.dto;

import com.falcon.jhas.domain.enumeration.SensorType;

import java.util.List;

public record SensorForSaveDTO(
        String name,
        String description,
        SensorType sensorType,
        List<SensorActionFromClientDTO> sensorActions
) implements BaseSensorDTO {

    public static SensorForSaveDTO createBase( String name, String description,SensorType sensorType) {
        return new SensorForSaveDTO(name, description, sensorType, null);
    }

    public static SensorForSaveDTO createWithActions(
            String name, String description,SensorType sensorType, List<SensorActionFromClientDTO> sensorActions
    ) {
        return new SensorForSaveDTO(name, description, sensorType, sensorActions);
    }
}
