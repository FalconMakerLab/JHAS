package com.falcon.jhas.web.handler;

import com.falcon.jhas.domain.SensorDataBucket;
import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.service.SensorDataBucketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyExtractors;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class SensorDataBucketHandler {
    private final SensorDataBucketService sensorDataBucketService;

    public SensorDataBucketHandler(SensorDataBucketService sensorDataBucketService) {
        this.sensorDataBucketService = sensorDataBucketService;
    }

    public Mono<ServerResponse> addData(ServerRequest serverRequest) {
        Mono<DataFromSensorDTO> dataFromSensorDTOMono = serverRequest.body(BodyExtractors.toMono(DataFromSensorDTO.class));
        Mono<ServerResponse> notFound = ServerResponse.notFound().build();
        return dataFromSensorDTOMono.log().flatMap(dataFromSensorDTO ->
                        ServerResponse
                                .status(HttpStatus.CREATED)
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(sensorDataBucketService.saveToBucket(dataFromSensorDTO), SensorDataBucket.class))
                .switchIfEmpty(notFound);
    }
}
