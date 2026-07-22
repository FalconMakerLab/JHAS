package com.falcon.jhas.service.factory;

import com.falcon.jhas.domain.SensorAction;
import com.falcon.jhas.dto.SensorActionFromClientDTO;

public final class SensorActionFactory {

    public static SensorAction from(SensorActionFromClientDTO dto) {
        return SensorAction.builder()
                .id(dto.id())
                .action(dto.action())
                .sensorName(dto.sensorName())
                .query(dto.query())
                .headers(dto.headers())
                .requestType(dto.requestType()).build();
    }
}
