package com.falcon.jhas.service.impl;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.domain.enumeration.SensorType;
import com.falcon.jhas.dto.SensorActionForReturnDTO;
import com.falcon.jhas.dto.SensorActionFromClientDTO;
import com.falcon.jhas.dto.SensorForReturnDTO;
import com.falcon.jhas.dto.SensorForSaveDTO;
import com.falcon.jhas.repository.SensorRepo;
import com.falcon.jhas.service.SensorActionService;
import com.falcon.jhas.service.SensorService;
import com.falcon.jhas.service.factory.SensorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Service
public class SensorServiceImpl implements SensorService {

    private final Logger log = LoggerFactory.getLogger(SensorServiceImpl.class);

    private final SensorRepo sensorRepo;
    private final SensorActionService sensorActionService;

    public SensorServiceImpl(SensorRepo sensorRepo, SensorActionService sensorActionService) {
        this.sensorRepo = sensorRepo;
        this.sensorActionService = sensorActionService;
    }

    @Override
    public Mono<SensorForReturnDTO> save(SensorForSaveDTO sensorDTO) {
        log.info("Request for save sensor: {}", sensorDTO);
        Instant currentTime = Instant.now();
        return sensorRepo.findById(sensorDTO.name()).flatMap(foundSensor -> {
            Sensor forSave = SensorFactory.createUpdated(sensorDTO, foundSensor);
            return sensorRepo.save(forSave);
        }).switchIfEmpty(Mono.defer(() -> {
            Sensor sensorForSave = SensorFactory.createForSave(sensorDTO, currentTime);
            return sensorRepo.save(sensorForSave);
        })).map(SensorForReturnDTO::from);
    }

    @Override
    public Mono<SensorForReturnDTO> saveWithActions(SensorForSaveDTO sensorDTO) {
        log.info("Request for save sensor with actions: {}", sensorDTO);
        return save(sensorDTO)
                .flatMap(sensorForReturnDTO -> {
                    List<SensorActionFromClientDTO> actions = sensorDTO.sensorActions();

                    if (actions == null || actions.isEmpty()) {
                        return Mono.just(sensorForReturnDTO);
                    }

                    return Flux.fromIterable(actions)
                            .flatMap(sensorActionService::save)
                            .collectList()
                            .map(savedActions ->
                                    SensorForReturnDTO.from(sensorForReturnDTO, savedActions));
                });
    }

    @Override
    public Mono<Void> delete(SensorForSaveDTO sensorDTO) {
        log.info("Request for delete sensor: {}", sensorDTO);
        return sensorRepo.deleteById(sensorDTO.name());
    }

    @Override
    public Mono<SensorForReturnDTO> updateLastSeenByCurrentTime(String name) {
        log.info("Request for update last seen date and time for sensor with name {}", name);
        return sensorRepo.findById(name).flatMap(sensor -> {
            Sensor sensorForUpdate = sensor.copy().lastSeen(Instant.now()).build();
            return sensorRepo.save(sensorForUpdate);
        }).map(SensorForReturnDTO::from);
    }


    @Override
    public Mono<Page<SensorForReturnDTO>> getAll(Pageable page) {
        log.info("Request for getAll : {}", page);
        return sensorRepo.findAllBy(page).collectList()
                .flatMap(sensors -> {
                    List<String> sensorActionNames = sensors.stream()
                            .filter(sensor -> Objects.equals(sensor.getSensorType(), SensorType.ACTION))
                            .map(Sensor::getName).toList();

                    return sensorActionService.getActionsForSensors(sensorActionNames)
                            .map(sensorActionMap -> sensors.stream()
                                    .map(sensor -> {
                                        List<SensorActionForReturnDTO> actions = sensorActionMap.getOrDefault(sensor.getName(), List.of());
                                        return SensorForReturnDTO.from(sensor, actions);
                                    })
                                    .toList()
                            );

                })
                .zipWith(sensorRepo.count())
                .map(result  -> new PageImpl<>(
                        result .getT1(),
                        page,
                        result .getT2()
                ));
    }

    @Override
    public Mono<SensorForReturnDTO> updateLastData(String sensorName, String lastData, String uomForLastData) {
        log.debug("Request for update last data: {}, {}", sensorName, lastData);
        return sensorRepo.findById(sensorName).log().flatMap(sensor -> {
            log.debug("Sensor found: {}", sensor);
            Sensor sensorForSave = sensor.copy().lastData(lastData).uomForLastData(uomForLastData)
                    .lastSeen(Instant.now()).build();
            return sensorRepo.save(sensorForSave);
        }).map(SensorForReturnDTO::from);
    }

    @Override
    public Mono<SensorForReturnDTO> getById(String name) {
        log.debug("Request for get sensor by id: {}", name);
        return sensorRepo.findById(name).map(SensorForReturnDTO::from)
                .flatMap(dto -> {
                    if (dto.sensorType() == SensorType.ACTION) {
                        return sensorActionService.getSensorActions(dto.name())
                                .collectList()
                                .map(list -> SensorForReturnDTO.from(dto, list));
                    } else {
                        return Mono.just(dto);
                    }
                });
    }
}
