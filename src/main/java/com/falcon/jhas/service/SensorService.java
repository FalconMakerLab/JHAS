package com.falcon.jhas.service;

import com.falcon.jhas.dto.SensorForReturnDTO;
import com.falcon.jhas.dto.SensorForSaveDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Mono;

public interface SensorService {

    Mono<SensorForReturnDTO> save(SensorForSaveDTO sensorDTO);

    Mono<SensorForReturnDTO> saveWithActions(SensorForSaveDTO sensorDTO);

    Mono<Void> delete(SensorForSaveDTO sensorForSaveDTO);

    Mono<SensorForReturnDTO> updateLastSeenByCurrentTime(String name);

    Mono<Page<SensorForReturnDTO>> getAll(Pageable page);

    Mono<SensorForReturnDTO> updateLastData(String sensorName, String lastData, String uomForLastData);

    /**
     * Get sensor by name. Attach all actions to the sensor.
     * @param name sensor name. Must not be null.
     * @return sensor dto.
     */
    Mono<SensorForReturnDTO> getById(String name);
}
