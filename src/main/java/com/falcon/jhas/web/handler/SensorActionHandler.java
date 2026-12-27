package com.falcon.jhas.web.handler;

import com.falcon.jhas.dto.SensorActionForReturnDTO;
import com.falcon.jhas.dto.SensorActionFromClientDTO;
import com.falcon.jhas.service.SensorActionService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyExtractors;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class SensorActionHandler {

    public final SensorActionService sensorActionService;

    public SensorActionHandler(SensorActionService sensorActionService) {
        this.sensorActionService = sensorActionService;
    }

    public Mono<ServerResponse> createSensorAction(ServerRequest serverRequest) {
        Mono<SensorActionFromClientDTO> dto = serverRequest.body(BodyExtractors.toMono(SensorActionFromClientDTO.class));
        return dto.log().flatMap(dtoMap ->
                ServerResponse.status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(sensorActionService.save(dtoMap), SensorActionForReturnDTO.class));
    }

    public Mono<ServerResponse> updateSensorAction(ServerRequest serverRequest) {
        Mono<SensorActionFromClientDTO> dto = serverRequest.body(BodyExtractors.toMono(SensorActionFromClientDTO.class));
        return dto.log().flatMap(dtoMap ->
                ServerResponse.status(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(sensorActionService.save(dtoMap), SensorActionForReturnDTO.class));
    }

    public Mono<ServerResponse> getSensorActions(ServerRequest serverRequest) {
        String sensorName = serverRequest.pathVariable("sensorName");
        return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
                .body(sensorActionService.getSensorActions(sensorName), SensorActionForReturnDTO.class);
    }

    public Mono<ServerResponse> deleteSensorAction(ServerRequest serverRequest) {
        String actionId = serverRequest.pathVariable("actionId");
        return ServerResponse.noContent().build(sensorActionService.delete(actionId));
    }

    public Mono<ServerResponse> executeSensorAction(ServerRequest serverRequest) {
        String actionId = serverRequest.pathVariable("actionId");
        return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
                .body(sensorActionService.executeRequest(actionId), JsonNode.class);
    }
}
