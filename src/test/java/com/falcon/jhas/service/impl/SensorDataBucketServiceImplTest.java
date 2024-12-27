package com.falcon.jhas.service.impl;

import com.falcon.jhas.domain.SensorData;
import com.falcon.jhas.domain.SensorDataBucket;
import com.falcon.jhas.domain.enumeration.SensorType;
import com.falcon.jhas.dto.*;
import com.falcon.jhas.repository.SensorDataBucketRepo;
import com.falcon.jhas.service.MongoIndexCreatorService;
import com.falcon.jhas.service.SensorDataBucketService;
import com.falcon.jhas.service.SensorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class SensorDataBucketServiceImplTest {

    private SensorDataBucketRepo sensorDataBucketRepoMock;

    private SensorService sensorServiceMock;

    private SensorDataBucketService service;

    private MongoIndexCreatorService mongoIndexCreatorServiceMock;

    private SensorForReturnDTO sensorForReturnMock;

    private final ArgumentCaptor<SensorDataBucket> sensorDataBucketCaptor = ArgumentCaptor.forClass(SensorDataBucket.class);

    @BeforeEach
    void setUp() {
        sensorDataBucketRepoMock = Mockito.mock(SensorDataBucketRepo.class);
        sensorServiceMock = Mockito.mock(SensorService.class);
        mongoIndexCreatorServiceMock = Mockito.mock(MongoIndexCreatorService.class);

        service = new SensorDataBucketServiceImpl(sensorDataBucketRepoMock, sensorServiceMock, mongoIndexCreatorServiceMock);

        if (sensorForReturnMock == null)
            sensorForReturnMock = new SensorForReturnDTO("name", "desc", Instant.now(),
                    Instant.now(), SensorType.READ, "123.23", "C");

        Mockito.clearInvocations(sensorDataBucketRepoMock);
    }

    @Test
    public void saveToBucketWhenNewShouldBeSaved() {
        // GIVEN
        String sensorName = "cool sensor";
        String unitOfMeasureName = "Fahrenheit";
        String unitOfMeasureShortcut = "F";
        Instant readingDate = Instant.parse("2023-12-29T18:31:00.00Z");
        BigDecimal readingValue = BigDecimal.valueOf(23.03);
        DataFromSensorDTO dataFromSensorDTO = new DataFromSensorDTO(
                sensorName, unitOfMeasureName, unitOfMeasureShortcut, readingDate, readingValue
        );

        BoundaryDTO expectedBoundary = new BoundaryDTO(
                Instant.parse("2023-12-29T18:00:00.00Z"),
                Instant.parse("2023-12-29T18:59:59.999Z")
        );

        SensorDataSheetDTO sensorDataSheetDTO = SensorDataSheetDTO.createForSave(expectedBoundary, dataFromSensorDTO);

        SensorDataBucket dataAfterSaveMock = SensorDataBucket.createForSave(dataFromSensorDTO, sensorDataSheetDTO);

        // WHEN
        Mockito.doReturn(Mono.empty()).when(sensorDataBucketRepoMock)
                .findByStartDateAndEndDateAndSensorNameAndUnitOfMeasureName(any(), any(), any(), any());
        Mockito.doReturn(Mono.just(dataAfterSaveMock)).when(sensorDataBucketRepoMock).save(any());
        Mockito.doReturn(Mono.just(sensorForReturnMock)).when(sensorServiceMock).updateLastData(any(String.class), any(String.class), any(String.class));

        Mono<SensorDataBucketDTO> result = service.saveToBucket(dataFromSensorDTO);

        // THEN
        StepVerifier.create(result)
                .expectNext(SensorDataBucketDTO.from(dataAfterSaveMock))
                .verifyComplete();

        verify(sensorDataBucketRepoMock, times(1))
                .findByStartDateAndEndDateAndSensorNameAndUnitOfMeasureName(
                        eq(expectedBoundary.startDate()), eq(expectedBoundary.endDate()),
                        eq(dataFromSensorDTO.sensorName()), eq(dataFromSensorDTO.unitOfMeasureName())
                );
        verify(sensorDataBucketRepoMock, times(1))
                .save(sensorDataBucketCaptor.capture());
        verify(sensorServiceMock, times(1))
                .updateLastData(sensorName, readingValue.toString() ,unitOfMeasureShortcut);

        SensorDataBucket sensorDataBucket = sensorDataBucketCaptor.getValue();
        assertThat(sensorDataBucket.getSensorName()).isEqualTo(sensorName);
        assertThat(sensorDataBucket.getUnitOfMeasureName()).isEqualTo(unitOfMeasureName);
        assertThat(sensorDataBucket.getStartDate()).isEqualTo(expectedBoundary.startDate());
        assertThat(sensorDataBucket.getEndDate()).isEqualTo(expectedBoundary.endDate());
        assertThat(sensorDataBucket.getTransactionsCount()).isEqualTo(1);
        assertThat(sensorDataBucket.getSummarizedValue()).isEqualTo(readingValue);
        assertThat(sensorDataBucket.getSensorDataList().size()).isEqualTo(1);

        SensorData sensorData = sensorDataBucket.getSensorDataList().get(0);
        assertThat(sensorData.getReadingDate()).isEqualTo(readingDate);
        assertThat(sensorData.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
        assertThat(sensorData.getValue()).isEqualTo(readingValue);
    }

    @Test
    public void saveToBucketWhenUpdatedShouldBeSaved() {
        // GIVEN
        String sensorName = "cool sensor";
        String unitOfMeasureName = "Fahrenheit";
        String unitOfMeasureShortcut = "F";
        Instant readingDate = Instant.parse("2023-12-29T18:31:00.00Z");
        BigDecimal readingValue = BigDecimal.valueOf(23.03);
        DataFromSensorDTO dataFromPersistedSensorDTO = new DataFromSensorDTO(
                sensorName, unitOfMeasureName, unitOfMeasureShortcut,
                readingDate.minus(1, ChronoUnit.MINUTES), readingValue
        );

        DataFromSensorDTO dataFromSensorDTO = new DataFromSensorDTO(
                sensorName, unitOfMeasureName, unitOfMeasureShortcut, readingDate, readingValue
        );


        BoundaryDTO expectedBoundary = new BoundaryDTO(
                Instant.parse("2023-12-29T18:00:00.00Z"),
                Instant.parse("2023-12-29T18:59:59.999Z")
        );

        SensorDataSheetDTO sensorDataSheetBeforeSave = SensorDataSheetDTO.createForSave(expectedBoundary, dataFromPersistedSensorDTO);
        SensorDataSheetDTO sensorDataSheetForSave = SensorDataSheetDTO.createForSave(expectedBoundary, dataFromPersistedSensorDTO);

        SensorDataBucket bucketBeforeSave = SensorDataBucket.createForSave(dataFromPersistedSensorDTO, sensorDataSheetBeforeSave);
        SensorDataBucket bucketAfterSaveMock = SensorDataBucket.createForSave(dataFromSensorDTO, sensorDataSheetForSave);

        // WHEN
        Mockito.doReturn(Mono.just(bucketBeforeSave)).when(sensorDataBucketRepoMock)
                .findByStartDateAndEndDateAndSensorNameAndUnitOfMeasureName(any(), any(), any(), any());
        Mockito.doReturn(Mono.just(bucketAfterSaveMock)).when(sensorDataBucketRepoMock).save(any());
        Mockito.doReturn(Mono.just(sensorForReturnMock)).when(sensorServiceMock).updateLastData(any(String.class), any(String.class), any(String.class));

        Mono<SensorDataBucketDTO> result = service.saveToBucket(dataFromSensorDTO);

        // THEN
        StepVerifier.create(result)
                .expectNext(SensorDataBucketDTO.from(bucketAfterSaveMock))
                .verifyComplete();

        verify(sensorDataBucketRepoMock, times(1))
                .findByStartDateAndEndDateAndSensorNameAndUnitOfMeasureName(
                        eq(expectedBoundary.startDate()), eq(expectedBoundary.endDate()),
                        eq(dataFromSensorDTO.sensorName()), eq(dataFromSensorDTO.unitOfMeasureName())
                );
        verify(sensorDataBucketRepoMock, times(1))
                .save(sensorDataBucketCaptor.capture());
        verify(sensorServiceMock, times(1))
                .updateLastData(sensorName, readingValue.toString() ,unitOfMeasureShortcut);

        SensorDataBucket sensorDataBucket = sensorDataBucketCaptor.getValue();
        assertThat(sensorDataBucket.getSensorName()).isEqualTo(sensorName);
        assertThat(sensorDataBucket.getUnitOfMeasureName()).isEqualTo(unitOfMeasureName);
        assertThat(sensorDataBucket.getStartDate()).isEqualTo(expectedBoundary.startDate());
        assertThat(sensorDataBucket.getEndDate()).isEqualTo(expectedBoundary.endDate());
        assertThat(sensorDataBucket.getTransactionsCount()).isEqualTo(2);
        assertThat(sensorDataBucket.getSummarizedValue()).isEqualTo(readingValue.add(readingValue));
        assertThat(sensorDataBucket.getSensorDataList().size()).isEqualTo(2);

        SensorData sensorDataOld = sensorDataBucket.getSensorDataList().get(0);
        assertThat(sensorDataOld.getReadingDate()).isEqualTo(readingDate.minus(1, ChronoUnit.MINUTES));
        assertThat(sensorDataOld.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
        assertThat(sensorDataOld.getValue()).isEqualTo(readingValue);

        SensorData sensorDataNew = sensorDataBucket.getSensorDataList().get(1);
        assertThat(sensorDataNew.getReadingDate()).isEqualTo(readingDate);
        assertThat(sensorDataNew.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
        assertThat(sensorDataNew.getValue()).isEqualTo(readingValue);
    }
}