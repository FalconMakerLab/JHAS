package com.falcon.jhas.repository;

import com.falcon.jhas.domain.SensorAction;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.repository.reactive.ReactiveSortingRepository;
import reactor.core.publisher.Flux;

public interface SensorActionRepo extends ReactiveMongoRepository<SensorAction, String>, ReactiveSortingRepository<SensorAction, String> {
    Flux<SensorAction> findSensorActionBySensorName(String sensorName);
}
