package com.falcon.jhas.service;

import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataBucketDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface SensorDataBucketService {

    Mono<SensorDataBucketDTO> saveToBucket(DataFromSensorDTO dataFromSensorDTO);

    Flux<SensorDataBucketDTO> getData(Instant startDate, Instant endDate);

}
