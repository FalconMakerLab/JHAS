package com.falcon.jhas.service.impl;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.dto.SensorForReturnDTO;
import com.falcon.jhas.dto.SensorForSaveDTO;
import com.falcon.jhas.repository.SensorRepo;
import com.falcon.jhas.service.SensorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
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
        log.info("Request for save sensor: {}", sensorDTO);
        Instant currentTime = Instant.now();
         return sensorRepo.findById(sensorDTO.name()).flatMap(foundSensor -> {
             Sensor forSave = Sensor.createUpdated(sensorDTO, foundSensor);
             return sensorRepo.save(forSave);
         }).switchIfEmpty(Mono.defer(() -> {
                    Sensor sensorForSave = Sensor.from(sensorDTO);
                    sensorForSave.setCreationDate(currentTime);
                    return sensorRepo.save(sensorForSave);
                })).map(SensorForReturnDTO::from);
    }

    @Override
    public Mono<Void> delete(SensorForSaveDTO sensorDTO) {
        log.info("Request for delete sensor: {}", sensorDTO);
        return sensorRepo.delete(Sensor.from(sensorDTO));
    }

    @Override
    public Mono<SensorForReturnDTO> updateLastSeenByCurrentTime(String name) {
        log.info("Request for update last seen date and time for sensor with name {}", name);
        return sensorRepo.findById(name).map(sensor -> {
            sensor.setLastSeen(Instant.now());
            return sensor;
        }).map(SensorForReturnDTO::from);
    }

    @Override
    public Mono<Page<SensorForReturnDTO>> getAll(Pageable page) {
        log.info("Request for getAll : {}", page);
        return sensorRepo.findAllBy(page).collectList().zipWith(sensorRepo.count())
                .map(returnedPage -> new PageImpl<>(
                        returnedPage.getT1().stream().map(SensorForReturnDTO::from).toList(),
                        page,
                        returnedPage.getT2()
                ));
    }

    @Override
    public Mono<SensorForReturnDTO> updateLastData(String sensorName, String lastData, String uomForLastData) {
        log.debug("Request for update last data: {}, {}", sensorName, lastData);
        return sensorRepo.findById(sensorName).log().flatMap(sensor -> {
            log.debug("Sensor found: {}", sensor);
            sensor.setLastSeen(Instant.now());
            sensor.setLastData(lastData);
            sensor.setUomForLastData(uomForLastData);
            return sensorRepo.save(sensor);
        }).map(SensorForReturnDTO::from);
    }
}
