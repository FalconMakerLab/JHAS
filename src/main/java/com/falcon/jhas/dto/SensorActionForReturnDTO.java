package com.falcon.jhas.dto;

import com.falcon.jhas.domain.SensorAction;

public record SensorActionForReturnDTO(
        String id,

        String sensorName,

        String action,

        String query
) {
    public static SensorActionForReturnDTO from(SensorAction sensorAction) {
        return new SensorActionForReturnDTO(
                sensorAction.getId(), sensorAction.getSensorName(), sensorAction.getAction(), sensorAction.getQuery()
        );
    }
}
