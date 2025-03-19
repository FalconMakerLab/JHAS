package com.falcon.jhas.dto;

import com.falcon.jhas.domain.SensorAction;
import com.falcon.jhas.domain.enumeration.RequestType;

public record SensorActionForReturnDTO(
        String id,

        String sensorName,

        String action,

        String query,

        RequestType requestType
) {
    public static SensorActionForReturnDTO from(SensorAction sensorAction) {
        return new SensorActionForReturnDTO(
                sensorAction.getId(), sensorAction.getSensorName(), sensorAction.getAction(), sensorAction.getQuery(),
                sensorAction.getRequestType()
        );
    }
}
