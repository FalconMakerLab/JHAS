package com.falcon.jhas.repository;

import com.falcon.jhas.domain.SensorDataBucket;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface SensorDataBucketRepo extends ReactiveMongoRepository<SensorDataBucket, String> {

    Mono<SensorDataBucket> findByStartDateAndEndDateAndSensorNameAndUnitOfMeasureName(
            Instant startDate, Instant endDate, String sensorName, String unitOfMeasureName
    );

}
