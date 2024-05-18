package com.falcon.jhas.repository;

import com.falcon.jhas.domain.Sensor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.repository.reactive.ReactiveSortingRepository;
import reactor.core.publisher.Flux;

public interface SensorRepo extends ReactiveMongoRepository<Sensor, String>, ReactiveSortingRepository<Sensor, String> {
    Flux<Sensor> findAllBy(Pageable pageable);
}
