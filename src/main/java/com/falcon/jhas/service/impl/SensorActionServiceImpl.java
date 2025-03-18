package com.falcon.jhas.service.impl;

import com.falcon.jhas.dto.SensorActionForReturnDTO;
import com.falcon.jhas.dto.SensorActionFromClientDTO;
import com.falcon.jhas.repository.SensorActionRepo;
import com.falcon.jhas.service.SensorActionService;
import com.falcon.jhas.service.factory.SensorActionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class SensorActionServiceImpl implements SensorActionService {

    private final Logger log = LoggerFactory.getLogger(SensorActionServiceImpl.class);

    private final SensorActionRepo sensorActionRepo;

    public SensorActionServiceImpl(SensorActionRepo sensorActionRepo) {
        this.sensorActionRepo = sensorActionRepo;
    }

    @Override
    public Mono<SensorActionForReturnDTO> save(SensorActionFromClientDTO dto) {
        log.info("save sensor action: {}", dto);
        return sensorActionRepo.save(SensorActionFactory.from(dto))
                .map(SensorActionForReturnDTO::from);
    }

    @Override
    public Mono<Void> delete(SensorActionFromClientDTO dto) {
        log.info("delete sensor action: {}", dto);
        return sensorActionRepo.deleteById(dto.id());
    }

    @Override
    public Flux<SensorActionForReturnDTO> getSensorActions(String sensorName) {
        log.info("get sensor actions: {}", sensorName);
        return sensorActionRepo.findSensorActionBySensorName(sensorName)
                .map(SensorActionForReturnDTO::from);
    }
}
