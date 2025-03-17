package com.falcon.jhas.dto;

public record SensorActionFromClientDTO(
        Long id,

        String sensorName,

        String action,

        String query
) {
}
