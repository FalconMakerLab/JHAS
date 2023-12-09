package com.falcon.jhas.service;

import com.falcon.jhas.dto.SensorForReturnDTO;
import com.falcon.jhas.dto.SensorForSaveDTO;
import reactor.core.publisher.Mono;

public interface SensorService {

    Mono<SensorForReturnDTO> save(SensorForSaveDTO sensorDTO);

    Mono<Void> delete(SensorForSaveDTO sensorForSaveDTO);

    Mono<SensorForReturnDTO> updateLastSeenByCurrentTime(String name);

}
