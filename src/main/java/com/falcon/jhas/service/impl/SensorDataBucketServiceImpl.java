package com.falcon.jhas.service.impl;

import com.falcon.jhas.domain.SensorData;
import com.falcon.jhas.domain.SensorDataBucket;
import com.falcon.jhas.dto.BoundaryDTO;
import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataSheetDTO;
import com.falcon.jhas.repository.SensorDataBucketRepo;
import com.falcon.jhas.service.SensorDataBucketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class SensorDataBucketServiceImpl implements SensorDataBucketService {
    private final Logger log = LoggerFactory.getLogger(SensorDataBucketServiceImpl.class);
    private static final long TIME_RANGE_TO_END_BOUNDARY = 59;

    private final SensorDataBucketRepo sensorDataBucketRepo;

    public SensorDataBucketServiceImpl(SensorDataBucketRepo sensorDataBucketRepo) {
        this.sensorDataBucketRepo = sensorDataBucketRepo;
    }

    @Override
    public void saveToBucket(DataFromSensorDTO dataFromSensorDTO) {
        log.debug("Request for save to bucket: {}", dataFromSensorDTO);
        BoundaryDTO boundary = calculateBoundary(dataFromSensorDTO);
        sensorDataBucketRepo.findByStartDateAndEndDate(boundary.startDate(), boundary.endDate())
                .switchIfEmpty(Mono.defer(() -> {
                    SensorDataSheetDTO sensorDataSheet = SensorDataSheetDTO.createForSave(boundary, dataFromSensorDTO);
                    SensorDataBucket sensorDataBucket = SensorDataBucket.createNew(dataFromSensorDTO, sensorDataSheet);
                    return sensorDataBucketRepo.save(sensorDataBucket);
                }))
                .flatMap(sensorDataBucket -> {
                    SensorDataSheetDTO sensorDataSheetDTO = createSensorDataSheetForUpdate(dataFromSensorDTO, sensorDataBucket);
                    SensorDataBucket bucketForUpdate = SensorDataBucket.update(sensorDataBucket, sensorDataSheetDTO);
                    return sensorDataBucketRepo.save(bucketForUpdate);
                });
    }

    private SensorDataSheetDTO createSensorDataSheetForUpdate(DataFromSensorDTO dataFromSensor, SensorDataBucket oldBucket) {
        List<SensorData> sensorDataList = getUpdatedSensorData(dataFromSensor, oldBucket);

        Integer transactionsCount = oldBucket.getTransactionsCount() + 1;
        BigDecimal summarizedValue = oldBucket.getSummarizedValue().add(dataFromSensor.value());
        return SensorDataSheetDTO
                .createForUpdate(transactionsCount, summarizedValue, sensorDataList);
    }

    private List<SensorData> getUpdatedSensorData(DataFromSensorDTO dataFromSensor, SensorDataBucket oldBucket) {
        List<SensorData> sensorDataList = oldBucket.getSensorDataList();
        SensorData sensorData = SensorData.create(dataFromSensor.value(), dataFromSensor.readingDate());
        sensorDataList.add(sensorData);
        return sensorDataList;
    }


    private BoundaryDTO calculateBoundary(DataFromSensorDTO dataFromSensorDTO) {
        Instant readingDate = dataFromSensorDTO.readingDate();
        Instant startDate = readingDate.truncatedTo(ChronoUnit.HOURS);
        Instant endDate = startDate.plus(TIME_RANGE_TO_END_BOUNDARY, ChronoUnit.MINUTES);

        return new BoundaryDTO(startDate, endDate);
    }
}
