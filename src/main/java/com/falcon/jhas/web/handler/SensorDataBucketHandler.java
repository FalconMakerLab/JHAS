package com.falcon.jhas.web.handler;

import com.falcon.jhas.domain.SensorDataBucket;
import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataBucketDTO;
import com.falcon.jhas.service.SensorDataBucketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyExtractors;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class SensorDataBucketHandler {

    public static final String SENSOR_NAME = "sensorName";
    public static final String UOM_SHORTCUT = "uomShortcut";
    public static final String DATE_FROM_PARAM = "dateFrom";
    public static final String DATE_TO_PARAM = "dateTo";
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

    public Mono<ServerResponse> getDataForBoundary(ServerRequest serverRequest) {
        Instant currentInstant = Instant.now();
        String sensorName = serverRequest.queryParam(SENSOR_NAME)
                .orElseThrow(() ->  new RuntimeException(SENSOR_NAME + "required"));
        String uomShort = serverRequest.queryParam(UOM_SHORTCUT)
                .orElseThrow(() ->  new RuntimeException(UOM_SHORTCUT + " required"));
        Instant dateFrom = Instant.parse(serverRequest.queryParam(DATE_FROM_PARAM)
                .orElse(currentInstant.minus(1, ChronoUnit.DAYS).toString()));
        Instant dateTo = Instant.parse(serverRequest.queryParam(DATE_TO_PARAM)
                .orElse(currentInstant.toString()));
        return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
                .body(sensorDataBucketService.getData(sensorName, uomShort, dateFrom, dateTo), SensorDataBucketDTO.class);
    }
}
