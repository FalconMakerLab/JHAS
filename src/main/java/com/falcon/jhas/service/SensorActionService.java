package com.falcon.jhas.service;

import com.falcon.jhas.dto.SensorActionForReturnDTO;
import com.falcon.jhas.dto.SensorActionFromClientDTO;
import com.fasterxml.jackson.databind.JsonNode;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

public interface SensorActionService {

    Mono<SensorActionForReturnDTO> save(SensorActionFromClientDTO dto);

    Mono<Void> delete(String actionId);

    Flux<SensorActionForReturnDTO> getSensorActions(String sensorName);

    Mono<SensorActionForReturnDTO> getById(String actionId);

    Mono<JsonNode> executeRequest(String actionId);

    Mono<Map<String, List<SensorActionForReturnDTO>>> getActionsForSensors(List<String> sensorNames);
}
