package com.falcon.jhas.dto;

import com.falcon.jhas.domain.ActionHeader;
import com.falcon.jhas.domain.SensorAction;
import com.falcon.jhas.domain.enumeration.RequestType;

import java.util.List;

public record SensorActionForReturnDTO(
        String id,

        String sensorName,

        String action,

        String query,

        List<ActionHeader> headers,

        RequestType requestType
) {
    public static SensorActionForReturnDTO from(SensorAction sensorAction) {
        return new SensorActionForReturnDTO(
                sensorAction.getId(), sensorAction.getSensorName(), sensorAction.getAction(), sensorAction.getQuery(),
                sensorAction.getHeaders(), sensorAction.getRequestType()
        );
    }
}
