package com.falcon.jhas.service;

import com.falcon.jhas.dto.SensorActionForReturnDTO;
import com.falcon.jhas.dto.SensorActionFromClientDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface SensorActionService {

    Mono<SensorActionForReturnDTO> save(SensorActionFromClientDTO dto);

    Mono<SensorActionForReturnDTO> delete(SensorActionFromClientDTO dto);

    Flux<SensorActionForReturnDTO> getSensorActions(String sensorName);
}
