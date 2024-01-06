package com.falcon.jhas.integration.web;

import com.falcon.jhas.domain.SensorData;
import com.falcon.jhas.domain.SensorDataBucket;
import com.falcon.jhas.dto.BoundaryDTO;
import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataBucketDTO;
import com.falcon.jhas.dto.SensorDataSheetDTO;
import com.falcon.jhas.repository.SensorDataBucketRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SensorDataBucketControllerIntegrationTest {

    public static final String SENOR_NAME = "custom sensor";
    public static final String UNIT_OF_MEASURE_NAME = "Celsius";
    public static final String UNIT_OF_MEASURE_SHORTCUT = "C";
    public static final Instant READING_DATE = Instant.parse("2023-12-30T06:11:00.00Z");
    public static final BigDecimal VALUE = BigDecimal.valueOf(22.3);
    public static final Instant BOUNDARY_START_DATE = Instant.parse("2023-12-30T06:00:00.00Z");
    public static final Instant BOUNDARY_END_DATE = Instant.parse("2023-12-30T06:59:59.999Z");
    private static final String API_ENDPOINT = "/api/sensor-data-bucket";

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private SensorDataBucketRepo sensorDataBucketRepo;

    @BeforeEach
    public void beforeEach() {
        sensorDataBucketRepo.deleteAll().block();
    }

    @Test
    void saveFirstDataToBucket() {
        DataFromSensorDTO dataFromSensor = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        webTestClient
                .post().uri(API_ENDPOINT)
                .accept(MediaType.APPLICATION_JSON)
                .body(Mono.just(dataFromSensor), DataFromSensorDTO.class)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SensorDataBucketDTO.class).value(data -> {
                    assertThat(data.sensorName()).isEqualTo(SENOR_NAME);
                    assertThat(data.unitOfMeasureName()).isEqualTo(UNIT_OF_MEASURE_NAME);
                    assertThat(data.unitOfMeasureShortcut()).isEqualTo(UNIT_OF_MEASURE_SHORTCUT);
                    assertThat(data.startDate()).isEqualTo(BOUNDARY_START_DATE);
                    assertThat(data.endDate()).isEqualTo(BOUNDARY_END_DATE);
                    assertThat(data.transactionsCount()).isEqualTo(1);
                    assertThat(data.summarizedValue()).isEqualTo(VALUE);

                    List<SensorData> dataList = data.sensorDataList();
                    SensorData firstDataFromList = dataList.get(0);
                    assertThat(firstDataFromList.getValue()).isEqualTo(VALUE);
                    assertThat(firstDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromList.getReadingDate()).isEqualTo(READING_DATE);
                });
    }

    @Test
    void saveSecondDataToBucketWhenReadingDateIsBoundaryEndDate() {

        DataFromSensorDTO dataFromSensorToPersist = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        BoundaryDTO boundaryDTO = new BoundaryDTO(BOUNDARY_START_DATE, BOUNDARY_END_DATE);
        SensorDataSheetDTO sensorDataSheet = SensorDataSheetDTO.createForSave(boundaryDTO, dataFromSensorToPersist);
        SensorDataBucket persistedBucket = SensorDataBucket.createForSave(dataFromSensorToPersist, sensorDataSheet);
        sensorDataBucketRepo.save(persistedBucket).block();

        Instant readingDateForSecondEntry = BOUNDARY_END_DATE;
        BigDecimal valueForSecondEntry = VALUE.add(BigDecimal.valueOf(12.33));
        DataFromSensorDTO dataFromSensorToAttach = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, readingDateForSecondEntry, valueForSecondEntry
        );

        webTestClient
                .post().uri(API_ENDPOINT)
                .accept(MediaType.APPLICATION_JSON)
                .body(Mono.just(dataFromSensorToAttach), DataFromSensorDTO.class)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SensorDataBucketDTO.class).value(data -> {
                    assertThat(data.sensorName()).isEqualTo(SENOR_NAME);
                    assertThat(data.unitOfMeasureName()).isEqualTo(UNIT_OF_MEASURE_NAME);
                    assertThat(data.unitOfMeasureShortcut()).isEqualTo(UNIT_OF_MEASURE_SHORTCUT);
                    assertThat(data.startDate()).isEqualTo(BOUNDARY_START_DATE);
                    assertThat(data.endDate()).isEqualTo(BOUNDARY_END_DATE);
                    assertThat(data.transactionsCount()).isEqualTo(2);
                    assertThat(data.summarizedValue()).isEqualTo(VALUE.add(valueForSecondEntry));

                    List<SensorData> dataList = data.sensorDataList();
                    assertThat(dataList.size()).isEqualTo(2);

                    SensorData firstDataFromList = dataList.get(0);
                    assertThat(firstDataFromList.getValue()).isEqualTo(VALUE);
                    assertThat(firstDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromList.getReadingDate()).isEqualTo(READING_DATE);

                    SensorData secondDataFromList = dataList.get(1);
                    assertThat(secondDataFromList.getValue()).isEqualTo(valueForSecondEntry);
                    assertThat(secondDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(secondDataFromList.getReadingDate()).isEqualTo(readingDateForSecondEntry);
                });
    }

    @Test
    void saveSecondDataToBucketWhenReadingDateIsBiggerThanBoundaryEndDate() {

        DataFromSensorDTO dataFromSensorToPersist = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        BoundaryDTO boundaryDTO = new BoundaryDTO(BOUNDARY_START_DATE, BOUNDARY_END_DATE);
        SensorDataSheetDTO sensorDataSheet = SensorDataSheetDTO.createForSave(boundaryDTO, dataFromSensorToPersist);
        SensorDataBucket persistedBucket = SensorDataBucket.createForSave(dataFromSensorToPersist, sensorDataSheet);
        sensorDataBucketRepo.save(persistedBucket).block();

        Instant readingDateForSecondEntry = BOUNDARY_END_DATE.plus(1, ChronoUnit.MILLIS);
        BigDecimal valueForSecondEntry = VALUE.add(BigDecimal.valueOf(12.33));
        DataFromSensorDTO dataFromSensorToAttach = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, readingDateForSecondEntry, valueForSecondEntry
        );
        Instant boundaryStartDataNextBucket = BOUNDARY_START_DATE.plus(1, ChronoUnit.HOURS);
        Instant boundaryEndDateNextBucket = BOUNDARY_END_DATE.plus(1, ChronoUnit.HOURS);

        webTestClient
                .post().uri(API_ENDPOINT)
                .accept(MediaType.APPLICATION_JSON)
                .body(Mono.just(dataFromSensorToAttach), DataFromSensorDTO.class)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SensorDataBucketDTO.class).value(data -> {
                    assertThat(data.sensorName()).isEqualTo(SENOR_NAME);
                    assertThat(data.unitOfMeasureName()).isEqualTo(UNIT_OF_MEASURE_NAME);
                    assertThat(data.unitOfMeasureShortcut()).isEqualTo(UNIT_OF_MEASURE_SHORTCUT);
                    assertThat(data.startDate()).isEqualTo(boundaryStartDataNextBucket);
                    assertThat(data.endDate()).isEqualTo(boundaryEndDateNextBucket);
                    assertThat(data.transactionsCount()).isEqualTo(1);
                    assertThat(data.summarizedValue()).isEqualTo(valueForSecondEntry);

                    List<SensorData> dataList = data.sensorDataList();
                    assertThat(dataList.size()).isEqualTo(1);

                    SensorData firstDataFromList = dataList.get(0);
                    assertThat(firstDataFromList.getValue()).isEqualTo(valueForSecondEntry);
                    assertThat(firstDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromList.getReadingDate()).isEqualTo(readingDateForSecondEntry);
                });

        verifyThatSensorDataBucketHasTwoEntry();
    }

    @Test
    void saveDataBucketForNewSensor() {
        final String newSensorName = "DHT11";

        DataFromSensorDTO dataFromSensorToPersist = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        BoundaryDTO boundaryDTO = new BoundaryDTO(BOUNDARY_START_DATE, BOUNDARY_END_DATE);
        SensorDataSheetDTO sensorDataSheet = SensorDataSheetDTO.createForSave(boundaryDTO, dataFromSensorToPersist);
        SensorDataBucket persistedBucket = SensorDataBucket.createForSave(dataFromSensorToPersist, sensorDataSheet);
        sensorDataBucketRepo.save(persistedBucket).block();

        Instant readingDateForSecondEntry = BOUNDARY_END_DATE;
        BigDecimal valueForSecondEntry = VALUE.add(BigDecimal.valueOf(12.33));
        DataFromSensorDTO dataFromSensorToSave = new DataFromSensorDTO(
                newSensorName, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, readingDateForSecondEntry, valueForSecondEntry
        );

        webTestClient
                .post().uri(API_ENDPOINT)
                .accept(MediaType.APPLICATION_JSON)
                .body(Mono.just(dataFromSensorToSave), DataFromSensorDTO.class)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SensorDataBucketDTO.class).value(data -> {
                    assertThat(data.sensorName()).isEqualTo(newSensorName);
                    assertThat(data.unitOfMeasureName()).isEqualTo(UNIT_OF_MEASURE_NAME);
                    assertThat(data.unitOfMeasureShortcut()).isEqualTo(UNIT_OF_MEASURE_SHORTCUT);
                    assertThat(data.startDate()).isEqualTo(BOUNDARY_START_DATE);
                    assertThat(data.endDate()).isEqualTo(BOUNDARY_END_DATE);
                    assertThat(data.transactionsCount()).isEqualTo(1);
                    assertThat(data.summarizedValue()).isEqualTo(valueForSecondEntry);

                    List<SensorData> dataList = data.sensorDataList();
                    assertThat(dataList.size()).isEqualTo(1);

                    SensorData firstDataFromList = dataList.get(0);
                    assertThat(firstDataFromList.getValue()).isEqualTo(valueForSecondEntry);
                    assertThat(firstDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromList.getReadingDate()).isEqualTo(readingDateForSecondEntry);

                });

        verifyThatSensorDataBucketHasTwoEntry();
    }

    @Test
    void saveDataBucketForNewUnitOfMeasure() {
        final String newUnitName = "Fahrenheit";
        final String newUnitShortcut = "F";

        DataFromSensorDTO dataFromSensorToPersist = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        BoundaryDTO boundaryDTO = new BoundaryDTO(BOUNDARY_START_DATE, BOUNDARY_END_DATE);
        SensorDataSheetDTO sensorDataSheet = SensorDataSheetDTO.createForSave(boundaryDTO, dataFromSensorToPersist);
        SensorDataBucket persistedBucket = SensorDataBucket.createForSave(dataFromSensorToPersist, sensorDataSheet);
        sensorDataBucketRepo.save(persistedBucket).block();

        Instant readingDateForSecondEntry = BOUNDARY_END_DATE;
        BigDecimal valueForSecondEntry = VALUE.add(BigDecimal.valueOf(12.33));
        DataFromSensorDTO dataFromSensorToSave = new DataFromSensorDTO(
                SENOR_NAME, newUnitName, newUnitShortcut, readingDateForSecondEntry, valueForSecondEntry
        );

        webTestClient
                .post().uri(API_ENDPOINT)
                .accept(MediaType.APPLICATION_JSON)
                .body(Mono.just(dataFromSensorToSave), DataFromSensorDTO.class)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SensorDataBucketDTO.class).value(data -> {
                    assertThat(data.sensorName()).isEqualTo(SENOR_NAME);
                    assertThat(data.unitOfMeasureName()).isEqualTo(newUnitName);
                    assertThat(data.unitOfMeasureShortcut()).isEqualTo(newUnitShortcut);
                    assertThat(data.startDate()).isEqualTo(BOUNDARY_START_DATE);
                    assertThat(data.endDate()).isEqualTo(BOUNDARY_END_DATE);
                    assertThat(data.transactionsCount()).isEqualTo(1);
                    assertThat(data.summarizedValue()).isEqualTo(valueForSecondEntry);

                    List<SensorData> dataList = data.sensorDataList();
                    assertThat(dataList.size()).isEqualTo(1);

                    SensorData firstDataFromList = dataList.get(0);
                    assertThat(firstDataFromList.getValue()).isEqualTo(valueForSecondEntry);
                    assertThat(firstDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromList.getReadingDate()).isEqualTo(readingDateForSecondEntry);

                });

        verifyThatSensorDataBucketHasTwoEntry();
    }

    private void verifyThatSensorDataBucketHasTwoEntry() {
        List<SensorDataBucket> sensorDataBuckets = sensorDataBucketRepo.findAll().collectList().block();
        assertThat(sensorDataBuckets).isNotNull();
        assertThat(sensorDataBuckets.size()).isEqualTo(2);
    }

}