package com.falcon.jhas.repository;

import com.falcon.jhas.domain.SensorDataBucket;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface SensorDataBucketRepo extends ReactiveMongoRepository<SensorDataBucket, String> {
}
