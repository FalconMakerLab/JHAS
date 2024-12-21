package com.falcon.jhas.service.impl;

import com.falcon.jhas.domain.SensorData;
import com.falcon.jhas.domain.SensorDataBucket;
import com.falcon.jhas.dto.BoundaryDTO;
import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataBucketDTO;
import com.falcon.jhas.dto.SensorDataSheetDTO;
import com.falcon.jhas.repository.SensorDataBucketRepo;
import com.falcon.jhas.service.SensorDataBucketService;
import com.falcon.jhas.service.SensorService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
public class SensorDataBucketServiceImpl implements SensorDataBucketService {
    private final Logger log = LoggerFactory.getLogger(SensorDataBucketServiceImpl.class);
    private static final long TIME_TO_END_BOUNDARY = 59;
    private static final long TIME_TO_END_BOUNDARY_MILLIS = 999;

    private final SensorDataBucketRepo sensorDataBucketRepo;
    private final SensorService sensorService;
    private final ReactiveMongoTemplate reactiveMongoTemplate;


    public SensorDataBucketServiceImpl(SensorDataBucketRepo sensorDataBucketRepo, SensorService sensorService,
                                       ReactiveMongoTemplate reactiveMongoTemplate) {
        this.sensorDataBucketRepo = sensorDataBucketRepo;
        this.sensorService = sensorService;
        this.reactiveMongoTemplate = reactiveMongoTemplate;
    }

    @PostConstruct
    public void ensureIndexCreation() {
        reactiveMongoTemplate.indexOps(SensorDataBucket.class)
                .ensureIndex(new Index().named("search_create_update_idx")
                        .on("startDate", Sort.Direction.ASC)
                        .on("endDate", Sort.Direction.DESC)
                        .on("sensorName", Sort.Direction.ASC)
                        .on("unitOfMeasureName",  Sort.Direction.ASC)
                        .unique()).block();
    }

    @Override
    public Mono<SensorDataBucketDTO> saveToBucket(DataFromSensorDTO dataFromSensorDTO) {
        log.info("Request to save to bucket {}", dataFromSensorDTO);
        return calculateBoundary(dataFromSensorDTO).log()
                .flatMap(boundary -> sensorDataBucketRepo
                // TODO returns non unique result for DataInitializer: .publishOn(Schedulers.boundedElastic()), upsert or findAndModify
                .findByStartDateAndEndDateAndSensorNameAndUnitOfMeasureName(
                        boundary.startDate(), boundary.endDate(),
                        dataFromSensorDTO.sensorName(), dataFromSensorDTO.unitOfMeasureName()
                ).log()
                .flatMap(sensorDataBucket -> {
                    log.debug("Bucket found preparing update {}", sensorDataBucket);
                    SensorDataSheetDTO sensorDataSheetDTO = createSensorDataSheetForUpdate(dataFromSensorDTO, sensorDataBucket);
                    SensorDataBucket bucketForUpdate = SensorDataBucket.createForUpdate(sensorDataBucket, sensorDataSheetDTO);
                    return sensorDataBucketRepo.save(bucketForUpdate);
                }).log()
                .switchIfEmpty(Mono.defer(() -> {
                    log.debug("Bucket does not meet the requirements or doesn't exists. Creating new bucket");
                    SensorDataSheetDTO sensorDataSheet = SensorDataSheetDTO.createForSave(boundary, dataFromSensorDTO);
                    SensorDataBucket sensorDataBucket = SensorDataBucket.createForSave(dataFromSensorDTO, sensorDataSheet);
                    return sensorDataBucketRepo.save(sensorDataBucket);
                })).log()
                .flatMap(savedData -> {
                    log.debug("Saved sensor {}", savedData);
                    String lastValue = dataFromSensorDTO.value().toString();
                    String uomForLastValue = dataFromSensorDTO.unitOfMeasureShortcut();
                    return sensorService.updateLastData(dataFromSensorDTO.sensorName(), lastValue, uomForLastValue)
                            .thenReturn(savedData);
                })
                .map(SensorDataBucketDTO::from))
                .retryWhen(
                        Retry.backoff(3, Duration.ofSeconds(2))
                                .filter(throwable -> throwable instanceof DuplicateKeyException)
                                .doBeforeRetry(retrySignal ->
                                        log.warn("Retrying due to DuplicateKeyException... Attempt number: {}", retrySignal.totalRetries()))
                );
    }

    @Override
    public Flux<SensorDataBucketDTO> getData(String sensorName, Instant startDate, Instant endDate) {
        log.info("Request for get data from {}, to {}", startDate, endDate);
        return sensorDataBucketRepo.findByStartDateBetweenOrEqual(sensorName, startDate, endDate)
                .sort(Comparator.comparing(SensorDataBucket::getStartDate).reversed())
                .map(SensorDataBucketDTO::from);
    }

    private SensorDataSheetDTO createSensorDataSheetForUpdate(DataFromSensorDTO dataFromSensor, SensorDataBucket oldBucket) {
        List<SensorData> sensorDataList = getUpdatedSensorData(dataFromSensor, oldBucket);

        Integer transactionsCount = oldBucket.getTransactionsCount() + 1;
        BigDecimal summarizedValue = oldBucket.getSummarizedValue().add(dataFromSensor.value());
        return SensorDataSheetDTO
                .createForUpdate(transactionsCount, summarizedValue, sensorDataList);
    }

    private List<SensorData> getUpdatedSensorData(DataFromSensorDTO dataFromSensor, SensorDataBucket oldBucket) {
        SensorData sensorData = SensorData.create(dataFromSensor.value(), dataFromSensor.readingDate());
        oldBucket.getSensorDataList().add(sensorData);
        return oldBucket.getSensorDataList();
    }

    private Mono<BoundaryDTO> calculateBoundary(DataFromSensorDTO dataFromSensorDTO) {
        Instant startDate = dataFromSensorDTO.readingDate().truncatedTo(ChronoUnit.HOURS);
        Instant endDate = startDate.plus(TIME_TO_END_BOUNDARY, ChronoUnit.MINUTES)
                .plus(TIME_TO_END_BOUNDARY, ChronoUnit.SECONDS)
                .plus(TIME_TO_END_BOUNDARY_MILLIS, ChronoUnit.MILLIS);

        return Mono.just(new BoundaryDTO(startDate, endDate));
    }
}
