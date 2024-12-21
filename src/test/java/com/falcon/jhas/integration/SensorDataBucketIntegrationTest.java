package com.falcon.jhas.integration;

import com.falcon.jhas.domain.SensorDataBucket;
import com.falcon.jhas.dto.BoundaryDTO;
import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataSheetDTO;
import com.falcon.jhas.repository.SensorDataBucketRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SensorDataBucketIntegrationTest extends AbstractMongoContainerTest {


    @Autowired
    private ReactiveMongoTemplate reactiveMongoTemplate;

    @Autowired
    private SensorDataBucketRepo sensorDataBucketRepo;

    @Test
    void testIndexCreation() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        DataFromSensorDTO dataFromSensorToPersist = new DataFromSensorDTO(
                "SENOR_NAME", "UNIT_OF_MEASURE_NAME", "UNIT_OF_MEASURE_SHORTCUT", now, BigDecimal.ONE
        );

        BoundaryDTO boundaryDTO = new BoundaryDTO(now, now);
        SensorDataSheetDTO sensorDataSheet = SensorDataSheetDTO.createForSave(boundaryDTO, dataFromSensorToPersist);
        SensorDataBucket persistedBucket = SensorDataBucket.createForSave(dataFromSensorToPersist, sensorDataSheet);
        SensorDataBucket duplicatedBucket = SensorDataBucket.createForSave(dataFromSensorToPersist, sensorDataSheet);
        sensorDataBucketRepo.insert(persistedBucket).block();

        assertThat(persistedBucket.getStartDate()).isEqualTo(duplicatedBucket.getStartDate());
        assertThat(persistedBucket.getEndDate()).isEqualTo(duplicatedBucket.getEndDate());
        assertThat(persistedBucket.getSensorName()).isEqualTo(duplicatedBucket.getSensorName());
        assertThat(persistedBucket.getUnitOfMeasureName()).isEqualTo(duplicatedBucket.getUnitOfMeasureName());

        assertThrows(DuplicateKeyException.class, () ->
                sensorDataBucketRepo.insert(duplicatedBucket).block());

    }
}
