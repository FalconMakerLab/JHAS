package com.falcon.jhas.service.impl;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.dto.SensorForReturnDTO;
import com.falcon.jhas.dto.SensorForSaveDTO;
import com.falcon.jhas.repository.SensorRepo;
import com.falcon.jhas.service.SensorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Service
public class SensorServiceImpl implements SensorService {

    private final Logger log = LoggerFactory.getLogger(SensorServiceImpl.class);

    private final SensorRepo sensorRepo;

    public SensorServiceImpl(SensorRepo sensorRepo) {
        this.sensorRepo = sensorRepo;
    }

    @Override
    public Mono<SensorForReturnDTO> save(SensorForSaveDTO sensorDTO) {
        log.debug("Request for save sensor: {}", sensorDTO);
        Instant currentTime = Instant.now();
         return sensorRepo.findById(sensorDTO.name()).switchIfEmpty(Mono.defer(() -> {
            Sensor sensorForSave = Sensor.from(sensorDTO);
            sensorForSave.setCreationDate(currentTime);
            return sensorRepo.save(sensorForSave);
        })).map(SensorForReturnDTO::from);
    }

    @Override
    public Mono<Void> delete(SensorForSaveDTO sensorDTO) {
        log.debug("Request for delete sensor: {}", sensorDTO);
        return sensorRepo.delete(Sensor.from(sensorDTO));
    }

    @Override
    public Mono<SensorForReturnDTO> updateLastSeenByCurrentTime(String name) {
        log.debug("Request for update last seen date and time for sensor with name {}", name);
        return sensorRepo.findById(name).map(sensor -> {
            sensor.setLastSeen(Instant.now());
            return sensor;
        }).map(SensorForReturnDTO::from);
    }
}
