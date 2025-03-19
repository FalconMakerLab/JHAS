package com.falcon.jhas.dto;

import com.falcon.jhas.domain.enumeration.RequestType;

public record SensorActionFromClientDTO(
        String id,

        String sensorName,

        String action,

        String query,

        RequestType requestType
) {
}
