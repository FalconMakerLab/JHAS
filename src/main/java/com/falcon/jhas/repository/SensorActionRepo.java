package com.falcon.jhas.repository;

import com.falcon.jhas.domain.SensorAction;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.repository.reactive.ReactiveSortingRepository;

public interface SensorActionRepo extends ReactiveMongoRepository<SensorAction, String>, ReactiveSortingRepository<SensorAction, String> {
}
