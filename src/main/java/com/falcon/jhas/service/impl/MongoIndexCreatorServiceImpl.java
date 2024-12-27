package com.falcon.jhas.service.impl;

import com.falcon.jhas.domain.SensorDataBucket;
import com.falcon.jhas.service.MongoIndexCreatorService;
import com.mongodb.client.result.DeleteResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;

@Service
public class MongoIndexCreatorServiceImpl implements MongoIndexCreatorService {

    private final Logger log = LoggerFactory.getLogger(MongoIndexCreatorServiceImpl.class);

    private final ReactiveMongoTemplate reactiveMongoTemplate;

    public MongoIndexCreatorServiceImpl(ReactiveMongoTemplate reactiveMongoTemplate) {
        this.reactiveMongoTemplate = reactiveMongoTemplate;
    }

    @Override
    public Mono<Void> ensureIndexCreation() {
        return removeDuplicatedBucketsBeforeRetry()
                .then(Mono.defer(() -> {
                    log.debug("Starting index creation process for the SensorDataBucket");
                    return reactiveMongoTemplate.indexOps(SensorDataBucket.class)
                            .ensureIndex(new Index().named("search_create_update_idx")
                                    .on("startDate", Sort.Direction.ASC)
                                    .on("endDate", Sort.Direction.DESC)
                                    .on("sensorName", Sort.Direction.ASC)
                                    .on("unitOfMeasureName",  Sort.Direction.ASC)
                                    .unique());
                }))
                .then();
    }

    private Mono<Void> removeDuplicatedBucketsBeforeRetry() {
        log.debug("Request for remove duplicated buckets before retry");
//        reactiveMongoTemplate.findAll(SensorDataBucket.class)
//                .doOnNext(bucket -> log.debug("Found bucket: {}", bucket))
//                .then().block();

        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.group("startDate", "endDate", "sensorName", "unitOfMeasureName")
                        .count().as("count"),
                Aggregation.match(Criteria.where("count").gt(1))
        );

        return reactiveMongoTemplate.aggregate(aggregation, "sensor_data_bucket", BucketAggregationResult.class)
                .subscribeOn(Schedulers.boundedElastic())
                .log().flatMap(aggregationResult -> {
                    log.debug("Found bucket for remove: {}", aggregationResult);
                    Query query = new Query();
                    query.addCriteria(Criteria.where("startDate").is(aggregationResult.id().startDate()));
                    query.addCriteria(Criteria.where("endDate").is(aggregationResult.id().endDate()));
                    query.addCriteria(Criteria.where("sensorName").is(aggregationResult.id().sensorName()));
                    query.addCriteria(Criteria.where("unitOfMeasureName").is(aggregationResult.id().unitOfMeasureName()));

                    // Perform the delete operation using the reconstructed query
                    return reactiveMongoTemplate.remove(query, SensorDataBucket.class);
                }).doOnNext(res -> log.debug("Delete result: {}", res)).log()
                .then()
                .doOnTerminate(() -> log.info("Duplicate buckets removed successfully."));
    }

    private Flux<DeleteResult> removeDuplicatedBucketsReactive() {
        log.debug("Request for remove duplicated buckets before retry");
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.group("startDate", "endDate", "sensorName", "unitOfMeasureName")
                        .count().as("count"),
                Aggregation.match(Criteria.where("count").gt(1))
        );

        return reactiveMongoTemplate.aggregate(aggregation, "sensor_data_bucket", SensorDataBucket.class)
                .subscribeOn(Schedulers.boundedElastic())
                .log().flatMap(bucket -> {
                    log.debug("Found bucket for remove: {}", bucket);
                    return reactiveMongoTemplate.remove(bucket);
                })
                .doOnTerminate(() -> log.info("Duplicate buckets removed successfully."));
    }

    private record BucketAggregationResult(
            BucketAggregationId id
    ) {}

    private record BucketAggregationId(
            Instant startDate, Instant endDate, String sensorName, String unitOfMeasureName
    ) {}
}
