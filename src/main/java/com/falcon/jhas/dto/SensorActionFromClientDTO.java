package com.falcon.jhas.dto;

public record SensorActionFromClientDTO(
        String id,

        String sensorName,

        String action,

        String query
) {
}
