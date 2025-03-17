package com.falcon.jhas.dto;

public record SensorActionForReturnDTO(
        Long id,

        String sensorName,

        String action,

        String query
) {
}
