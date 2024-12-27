package com.falcon.jhas.repository;

import com.falcon.jhas.domain.SensorDataBucket;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface SensorDataBucketRepo extends ReactiveMongoRepository<SensorDataBucket, String> {

    Mono<SensorDataBucket> findByStartDateAndEndDateAndSensorNameAndUnitOfMeasureName(
            Instant startDate, Instant endDate, String sensorName, String unitOfMeasureName
    );

    @Query("{'sensorName': ?0, 'startDate': {$gte: ?1, $lte:?2 }}")
    Flux<SensorDataBucket> findByStartDateBetweenOrEqual(
            String sensorName, Instant startDateFrom, Instant startDateTo
    );
}
