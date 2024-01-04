package com.falcon.jhas.service;

import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataBucketDTO;
import reactor.core.publisher.Mono;

public interface SensorDataBucketService {

    Mono<SensorDataBucketDTO> saveToBucket(DataFromSensorDTO dataFromSensorDTO);

}
