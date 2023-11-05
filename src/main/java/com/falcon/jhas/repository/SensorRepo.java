package com.falcon.jhas.repository;

import com.falcon.jhas.domain.Sensor;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface SensorRepo extends ReactiveMongoRepository<Sensor, String> {
}
