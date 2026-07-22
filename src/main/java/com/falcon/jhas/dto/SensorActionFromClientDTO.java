package com.falcon.jhas.dto;

import com.falcon.jhas.domain.ActionHeader;
import com.falcon.jhas.domain.enumeration.RequestType;

import java.util.List;

public record SensorActionFromClientDTO(
        String id,

        String sensorName,

        String action,

        String query,

        List<ActionHeader> headers,

        RequestType requestType
) {
}
