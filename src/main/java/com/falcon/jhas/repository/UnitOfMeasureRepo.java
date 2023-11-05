package com.falcon.jhas.repository;

import com.falcon.jhas.domain.UnitOfMeasure;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface UnitOfMeasureRepo extends ReactiveMongoRepository<UnitOfMeasure, String> {
}
