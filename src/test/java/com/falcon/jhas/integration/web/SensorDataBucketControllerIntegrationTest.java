package com.falcon.jhas.integration.web;

import com.falcon.jhas.config.Constants;
import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.domain.SensorData;
import com.falcon.jhas.domain.SensorDataBucket;
import com.falcon.jhas.domain.enumeration.SensorType;
import com.falcon.jhas.dto.BoundaryDTO;
import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataBucketDTO;
import com.falcon.jhas.dto.SensorDataSheetDTO;
import com.falcon.jhas.integration.AbstractMongoContainerTest;
import com.falcon.jhas.repository.SensorDataBucketRepo;
import com.falcon.jhas.repository.SensorRepo;
import com.falcon.jhas.service.factory.SensorFactory;
import com.falcon.jhas.util.InstantUtil;
import com.falcon.jhas.web.handler.SensorDataBucketHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SensorDataBucketControllerIntegrationTest extends AbstractMongoContainerTest {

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

    @Autowired
    private SensorRepo sensorRepo;

    @BeforeEach
    public void beforeEach() {
        sensorDataBucketRepo.deleteAll().block();
        sensorRepo.deleteAll().block();
    }

    @Test
    void saveFirstDataToBucket() {
        DataFromSensorDTO dataFromSensor = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        Sensor sensor = SensorFactory.create(SENOR_NAME, null, SensorType.READ);
        sensorRepo.save(sensor).block();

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
                    assertThat(data.averageOfReadings()).isEqualTo(VALUE);

                    List<SensorData> dataList = data.sensorDataList();
                    SensorData firstDataFromList = dataList.get(0);
                    assertThat(firstDataFromList.getValue()).isEqualTo(VALUE);
                    assertThat(firstDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromList.getReadingDate()).isEqualTo(READING_DATE);
                });

        Mono<Sensor> updatedSensor = sensorRepo.findById(SENOR_NAME);
        StepVerifier.create(updatedSensor)
                        .expectNextMatches(returnedSensor ->
                                                Objects.equals(returnedSensor.getName(), SENOR_NAME) &&
                                                Objects.equals(returnedSensor.getLastData(), VALUE.toString()) &&
                                                Objects.equals(returnedSensor.getUomForLastData(), UNIT_OF_MEASURE_SHORTCUT) &&
                                                InstantUtil.isEqualToTheMinuteToNow(returnedSensor.getLastSeen())
                                ).verifyComplete();
    }

    @Test
    void shouldHandleParallelSaveNewBucketRequest() {
        Sensor sensor = SensorFactory.create(SENOR_NAME, null, SensorType.READ);
        sensorRepo.save(sensor).block();

        var firstDataFromSensor= new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        var secondDataFromSensor = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT,
                READING_DATE.plus(1, ChronoUnit.SECONDS),
                VALUE.add(BigDecimal.valueOf(0.2))
        );

        CompletableFuture<WebTestClient.ResponseSpec> request1 = CompletableFuture.supplyAsync(() ->
                        webTestClient
                                .post().uri(API_ENDPOINT)
                                .accept(MediaType.APPLICATION_JSON)
                                .body(Mono.just(firstDataFromSensor), DataFromSensorDTO.class)
                                .exchange()
                );

        CompletableFuture<WebTestClient.ResponseSpec> request2 = CompletableFuture.supplyAsync(() ->
                webTestClient
                        .post().uri(API_ENDPOINT)
                        .accept(MediaType.APPLICATION_JSON)
                        .body(Mono.just(secondDataFromSensor), DataFromSensorDTO.class)
                        .exchange()
        );

        CompletableFuture.allOf(request1, request2).join();

        var response1 = request1.join();
        var response2 = request2.join();

        response1.expectStatus().isCreated();
        response2.expectStatus().isCreated();

        Flux<SensorDataBucket> sensorDataBucket = sensorDataBucketRepo.findAll();
        StepVerifier.create(sensorDataBucket)
                .expectNextMatches(bucket -> {
                    assertThat(bucket.getSensorName()).isEqualTo(SENOR_NAME);
                    assertThat(bucket.getUnitOfMeasureName()).isEqualTo(UNIT_OF_MEASURE_NAME);
                    assertThat(bucket.getUnitOfMeasureShortcut()).isEqualTo(UNIT_OF_MEASURE_SHORTCUT);
                    assertThat(bucket.getStartDate()).isEqualTo(BOUNDARY_START_DATE);
                    assertThat(bucket.getEndDate()).isEqualTo(BOUNDARY_END_DATE);
                    assertThat(bucket.getTransactionsCount()).isEqualTo(2);

                    BigDecimal summarizedValueExpected = firstDataFromSensor.value().add(secondDataFromSensor.value());
                    assertThat(bucket.getSummarizedValue()).isEqualTo(
                            summarizedValueExpected
                    );

                    BigDecimal averageOfReadings = summarizedValueExpected
                            .divide(BigDecimal.valueOf(bucket.getTransactionsCount()), Constants.ROUNDING_MODE)
                            .setScale(Constants.BIG_DEC_SCALE, Constants.ROUNDING_MODE);
                    assertThat(bucket.getAverageOfReadings()).isEqualTo(averageOfReadings);

                    List<SensorData> dataList = bucket.getSensorDataList().stream()
                            .sorted(Comparator.comparing(SensorData::getReadingDate)).toList();

                    SensorData firstDataFromList = dataList.get(0);
                    assertThat(firstDataFromList.getValue()).isEqualTo(VALUE);
                    assertThat(firstDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromList.getReadingDate()).isEqualTo(READING_DATE);

                    SensorData secondDataFromList = dataList.get(1);
                    assertThat(secondDataFromList.getValue()).isEqualTo(VALUE.add(BigDecimal.valueOf(0.2)));
                    assertThat(secondDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(secondDataFromList.getReadingDate())
                            .isEqualTo(READING_DATE.plus(1, ChronoUnit.SECONDS).truncatedTo(ChronoUnit.SECONDS));
                    return true;
                })
                // Flux completes after one element
                .expectComplete()
                .verify();
    }

    @Test
    void saveSecondDataToBucketWhenReadingDateIsBoundaryEndDate() {

        DataFromSensorDTO dataFromSensorToPersist = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        Sensor sensor = SensorFactory.create(SENOR_NAME, null, SensorType.READ);
        sensorRepo.save(sensor).block();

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
                    BigDecimal summarizedValueExpected = VALUE.add(valueForSecondEntry);
                    assertThat(data.summarizedValue()).isEqualTo(summarizedValueExpected);
                    BigDecimal averageOfReadingsExpected = summarizedValueExpected
                            .divide(BigDecimal.valueOf(data.transactionsCount()), Constants.ROUNDING_MODE)
                                    .setScale(Constants.BIG_DEC_SCALE, Constants.ROUNDING_MODE);
                    assertThat(data.averageOfReadings()).isEqualTo(averageOfReadingsExpected);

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

        Mono<Sensor> updatedSensor = sensorRepo.findById(SENOR_NAME);
        StepVerifier.create(updatedSensor)
                .expectNextMatches(returnedSensor ->
                        Objects.equals(returnedSensor.getName(), SENOR_NAME) &&
                                Objects.equals(returnedSensor.getLastData(), valueForSecondEntry.toString()) &&
                                Objects.equals(returnedSensor.getUomForLastData(), UNIT_OF_MEASURE_SHORTCUT) &&
                                InstantUtil.isEqualToTheMinuteToNow(returnedSensor.getLastSeen())
                ).verifyComplete();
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
                    assertThat(data.averageOfReadings()).isEqualTo(valueForSecondEntry);

                    List<SensorData> dataList = data.sensorDataList();
                    assertThat(dataList.size()).isEqualTo(1);

                    SensorData firstDataFromList = dataList.get(0);
                    assertThat(firstDataFromList.getValue()).isEqualTo(valueForSecondEntry);
                    assertThat(firstDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromList.getReadingDate()).isEqualTo(readingDateForSecondEntry);
                });

        verifyThatSensorDataBucketHasTwoEntries();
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
                    assertThat(data.averageOfReadings()).isEqualTo(valueForSecondEntry);

                    List<SensorData> dataList = data.sensorDataList();
                    assertThat(dataList.size()).isEqualTo(1);

                    SensorData firstDataFromList = dataList.get(0);
                    assertThat(firstDataFromList.getValue()).isEqualTo(valueForSecondEntry);
                    assertThat(firstDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromList.getReadingDate()).isEqualTo(readingDateForSecondEntry);

                });

        verifyThatSensorDataBucketHasTwoEntries();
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
                    assertThat(data.averageOfReadings()).isEqualTo(valueForSecondEntry);

                    List<SensorData> dataList = data.sensorDataList();
                    assertThat(dataList.size()).isEqualTo(1);

                    SensorData firstDataFromList = dataList.get(0);
                    assertThat(firstDataFromList.getValue()).isEqualTo(valueForSecondEntry);
                    assertThat(firstDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromList.getReadingDate()).isEqualTo(readingDateForSecondEntry);

                });

        verifyThatSensorDataBucketHasTwoEntries();
    }

    @Test
    public void getDataThatShouldReturnAllBuckedData() {
        // FIRST BUCKET
        DataFromSensorDTO dataFromSensorToPersistFirstRead = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        Instant readingDateForSecondRead = READING_DATE.plus(1, ChronoUnit.MINUTES);
        BigDecimal valueForSecondRead = VALUE.add(BigDecimal.ONE);
        DataFromSensorDTO dataFromSensorToPersistSecondRead = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT,
                readingDateForSecondRead, valueForSecondRead
        );

        BoundaryDTO boundaryDTO = new BoundaryDTO(BOUNDARY_START_DATE, BOUNDARY_END_DATE);
        SensorDataSheetDTO sensorDataSheet = SensorDataSheetDTO
                .createForSave(boundaryDTO, List.of(dataFromSensorToPersistFirstRead, dataFromSensorToPersistSecondRead));

        SensorDataBucket persistedBucket = SensorDataBucket.createForSave(dataFromSensorToPersistFirstRead, sensorDataSheet);

        sensorDataBucketRepo.save(persistedBucket).block();

        // FIRST BUCKET SECOND SENSOR FOR SKIP
        DataFromSensorDTO dataFromSensorToPersistFirstReadSecondSensor = new DataFromSensorDTO(
                SENOR_NAME + " ", UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        DataFromSensorDTO dataFromSensorToPersistSecondReadSecondSensor = new DataFromSensorDTO(
                SENOR_NAME + " ", UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT,
                readingDateForSecondRead, valueForSecondRead
        );

        BoundaryDTO boundaryDTOSecondSensor = new BoundaryDTO(BOUNDARY_START_DATE, BOUNDARY_END_DATE);
        SensorDataSheetDTO sensorDataSheetForSecondSensor = SensorDataSheetDTO
                .createForSave(boundaryDTOSecondSensor, List.of(dataFromSensorToPersistFirstReadSecondSensor, dataFromSensorToPersistSecondReadSecondSensor));

        SensorDataBucket persistedBucketSecondSensor = SensorDataBucket.createForSave(dataFromSensorToPersistFirstReadSecondSensor, sensorDataSheetForSecondSensor);

        sensorDataBucketRepo.save(persistedBucketSecondSensor).block();

        // SECOND BUCKET
        Instant readingDateForLatestBucket = READING_DATE.plus(1, ChronoUnit.HOURS);
        DataFromSensorDTO dataFromSensorToPersistInOtherBucket = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, readingDateForLatestBucket, VALUE
        );
        Instant boundaryStartDateForLatestBucket = BOUNDARY_START_DATE.plus(1, ChronoUnit.HOURS);
        Instant boundaryEndDateForLatestBucket = BOUNDARY_END_DATE.plus(1, ChronoUnit.HOURS);
        BoundaryDTO boundaryForLatestBucket = new BoundaryDTO(boundaryStartDateForLatestBucket, boundaryEndDateForLatestBucket);
        SensorDataSheetDTO sensorDataSheetForLatestBucket = SensorDataSheetDTO
                .createForSave(boundaryForLatestBucket, dataFromSensorToPersistInOtherBucket);
        SensorDataBucket persistedLatestBucket = SensorDataBucket
                .createForSave(dataFromSensorToPersistInOtherBucket, sensorDataSheetForLatestBucket);
        sensorDataBucketRepo.save(persistedLatestBucket).block();

        webTestClient
                .get().uri(uriBuilder -> uriBuilder.path(API_ENDPOINT)
                        .queryParam(SensorDataBucketHandler.SENSOR_NAME, SENOR_NAME)
                        .queryParam(SensorDataBucketHandler.DATE_FROM_PARAM, BOUNDARY_START_DATE)
                        .queryParam(SensorDataBucketHandler.DATE_TO_PARAM, boundaryStartDateForLatestBucket).build())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(SensorDataBucketDTO.class).value(data -> {
                    assertThat(data.size()).isEqualTo(2);
                    SensorDataBucketDTO latestBucket = data.get(0);

                    assertThat(latestBucket.sensorName()).isEqualTo(SENOR_NAME);
                    assertThat(latestBucket.unitOfMeasureName()).isEqualTo(UNIT_OF_MEASURE_NAME);
                    assertThat(latestBucket.unitOfMeasureShortcut()).isEqualTo(UNIT_OF_MEASURE_SHORTCUT);
                    assertThat(latestBucket.startDate()).isEqualTo(boundaryStartDateForLatestBucket);
                    assertThat(latestBucket.endDate()).isEqualTo(boundaryEndDateForLatestBucket);
                    assertThat(latestBucket.transactionsCount()).isEqualTo(1);
                    assertThat(latestBucket.summarizedValue()).isEqualTo(VALUE);

                    List<SensorData> dataListForLatestBucket = latestBucket.sensorDataList();
                    assertThat(dataListForLatestBucket.size()).isEqualTo(1);

                    SensorData firstDataFromLatestBucket = dataListForLatestBucket.get(0);
                    assertThat(firstDataFromLatestBucket.getValue()).isEqualTo(VALUE);
                    assertThat(firstDataFromLatestBucket.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromLatestBucket.getReadingDate()).isEqualTo(readingDateForLatestBucket);

                    // OLD BUCKET
                    SensorDataBucketDTO oldBucket = data.get(1);

                    assertThat(oldBucket.sensorName()).isEqualTo(SENOR_NAME);
                    assertThat(oldBucket.unitOfMeasureName()).isEqualTo(UNIT_OF_MEASURE_NAME);
                    assertThat(oldBucket.unitOfMeasureShortcut()).isEqualTo(UNIT_OF_MEASURE_SHORTCUT);
                    assertThat(oldBucket.startDate()).isEqualTo(BOUNDARY_START_DATE);
                    assertThat(oldBucket.endDate()).isEqualTo(BOUNDARY_END_DATE);
                    assertThat(oldBucket.transactionsCount()).isEqualTo(2);
                    assertThat(oldBucket.summarizedValue()).isEqualTo(VALUE.add(valueForSecondRead));

                    List<SensorData> dataListForOldBucket = oldBucket.sensorDataList();
                    assertThat(dataListForOldBucket.size()).isEqualTo(2);

                    SensorData firstDataFromOldBucket = dataListForOldBucket.get(0);
                    assertThat(firstDataFromOldBucket.getValue()).isEqualTo(VALUE);
                    assertThat(firstDataFromOldBucket.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromOldBucket.getReadingDate()).isEqualTo(READING_DATE);

                    SensorData secondDataFromOldBucket = dataListForOldBucket.get(1);
                    assertThat(secondDataFromOldBucket.getValue()).isEqualTo(valueForSecondRead);
                    assertThat(secondDataFromOldBucket.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(secondDataFromOldBucket.getReadingDate()).isEqualTo(readingDateForSecondRead);

                });
    }

    @Test
    public void getDataThatShouldReturnOldBucket() {
        // FIRST BUCKET
        DataFromSensorDTO dataFromSensorToPersistFirstRead = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        Instant readingDateForSecondRead = READING_DATE.plus(1, ChronoUnit.MINUTES);
        BigDecimal valueForSecondRead = VALUE.add(BigDecimal.ONE);
        DataFromSensorDTO dataFromSensorToPersistSecondRead = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT,
                readingDateForSecondRead, valueForSecondRead
        );

        BoundaryDTO boundaryDTO = new BoundaryDTO(BOUNDARY_START_DATE, BOUNDARY_END_DATE);
        SensorDataSheetDTO sensorDataSheet = SensorDataSheetDTO
                .createForSave(boundaryDTO, List.of(dataFromSensorToPersistFirstRead, dataFromSensorToPersistSecondRead));

        SensorDataBucket persistedBucket = SensorDataBucket.createForSave(dataFromSensorToPersistFirstRead, sensorDataSheet);

        sensorDataBucketRepo.save(persistedBucket).block();

        // SECOND BUCKET
        Instant readingDateForLatestBucket = READING_DATE.plus(1, ChronoUnit.HOURS);
        DataFromSensorDTO dataFromSensorToPersistInOtherBucket = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, readingDateForLatestBucket, VALUE
        );
        Instant boundaryStartDateForLatestBucket = BOUNDARY_START_DATE.plus(1, ChronoUnit.HOURS);
        Instant boundaryEndDateForLatestBucket = BOUNDARY_END_DATE.plus(1, ChronoUnit.HOURS);
        BoundaryDTO boundaryForLatestBucket = new BoundaryDTO(boundaryStartDateForLatestBucket, boundaryEndDateForLatestBucket);
        SensorDataSheetDTO sensorDataSheetForLatestBucket = SensorDataSheetDTO
                .createForSave(boundaryForLatestBucket, dataFromSensorToPersistInOtherBucket);
        SensorDataBucket persistedLatestBucket = SensorDataBucket
                .createForSave(dataFromSensorToPersistInOtherBucket, sensorDataSheetForLatestBucket);
        sensorDataBucketRepo.save(persistedLatestBucket).block();

        webTestClient
                .get().uri(uriBuilder -> uriBuilder.path(API_ENDPOINT)
                        .queryParam(SensorDataBucketHandler.SENSOR_NAME, SENOR_NAME)
                        .queryParam(SensorDataBucketHandler.DATE_FROM_PARAM, BOUNDARY_START_DATE)
                        .queryParam(
                                SensorDataBucketHandler.DATE_TO_PARAM,
                                boundaryStartDateForLatestBucket.minus(1, ChronoUnit.SECONDS)
                        ).build())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(SensorDataBucketDTO.class).value(data -> {
                    assertThat(data.size()).isEqualTo(1);
                    // OLD BUCKET
                    SensorDataBucketDTO oldBucket = data.get(0);

                    assertThat(oldBucket.sensorName()).isEqualTo(SENOR_NAME);
                    assertThat(oldBucket.unitOfMeasureName()).isEqualTo(UNIT_OF_MEASURE_NAME);
                    assertThat(oldBucket.unitOfMeasureShortcut()).isEqualTo(UNIT_OF_MEASURE_SHORTCUT);
                    assertThat(oldBucket.startDate()).isEqualTo(BOUNDARY_START_DATE);
                    assertThat(oldBucket.endDate()).isEqualTo(BOUNDARY_END_DATE);
                    assertThat(oldBucket.transactionsCount()).isEqualTo(2);
                    assertThat(oldBucket.summarizedValue()).isEqualTo(VALUE.add(valueForSecondRead));

                    List<SensorData> dataListForOldBucket = oldBucket.sensorDataList();
                    assertThat(dataListForOldBucket.size()).isEqualTo(2);

                    SensorData firstDataFromOldBucket = dataListForOldBucket.get(0);
                    assertThat(firstDataFromOldBucket.getValue()).isEqualTo(VALUE);
                    assertThat(firstDataFromOldBucket.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromOldBucket.getReadingDate()).isEqualTo(READING_DATE);

                    SensorData secondDataFromOldBucket = dataListForOldBucket.get(1);
                    assertThat(secondDataFromOldBucket.getValue()).isEqualTo(valueForSecondRead);
                    assertThat(secondDataFromOldBucket.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(secondDataFromOldBucket.getReadingDate()).isEqualTo(readingDateForSecondRead);

                });
    }

    @Test
    public void getDataThatShouldReturnLatestBucket() {
        // FIRST BUCKET
        DataFromSensorDTO dataFromSensorToPersistFirstRead = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, READING_DATE, VALUE
        );

        Instant readingDateForSecondRead = READING_DATE.plus(1, ChronoUnit.MINUTES);
        BigDecimal valueForSecondRead = VALUE.add(BigDecimal.ONE);
        DataFromSensorDTO dataFromSensorToPersistSecondRead = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT,
                readingDateForSecondRead, valueForSecondRead
        );

        BoundaryDTO boundaryDTO = new BoundaryDTO(BOUNDARY_START_DATE, BOUNDARY_END_DATE);
        SensorDataSheetDTO sensorDataSheet = SensorDataSheetDTO
                .createForSave(boundaryDTO, List.of(dataFromSensorToPersistFirstRead, dataFromSensorToPersistSecondRead));

        SensorDataBucket persistedBucket = SensorDataBucket.createForSave(dataFromSensorToPersistFirstRead, sensorDataSheet);

        sensorDataBucketRepo.save(persistedBucket).block();

        // SECOND BUCKET
        Instant readingDateForLatestBucket = READING_DATE.plus(1, ChronoUnit.HOURS);
        DataFromSensorDTO dataFromSensorToPersistInOtherBucket = new DataFromSensorDTO(
                SENOR_NAME, UNIT_OF_MEASURE_NAME, UNIT_OF_MEASURE_SHORTCUT, readingDateForLatestBucket, VALUE
        );
        Instant boundaryStartDateForLatestBucket = BOUNDARY_START_DATE.plus(1, ChronoUnit.HOURS);
        Instant boundaryEndDateForLatestBucket = BOUNDARY_END_DATE.plus(1, ChronoUnit.HOURS);
        BoundaryDTO boundaryForLatestBucket = new BoundaryDTO(boundaryStartDateForLatestBucket, boundaryEndDateForLatestBucket);
        SensorDataSheetDTO sensorDataSheetForLatestBucket = SensorDataSheetDTO
                .createForSave(boundaryForLatestBucket, dataFromSensorToPersistInOtherBucket);
        SensorDataBucket persistedLatestBucket = SensorDataBucket
                .createForSave(dataFromSensorToPersistInOtherBucket, sensorDataSheetForLatestBucket);
        sensorDataBucketRepo.save(persistedLatestBucket).block();

        webTestClient
                .get().uri(uriBuilder -> uriBuilder.path(API_ENDPOINT)
                        .queryParam(SensorDataBucketHandler.SENSOR_NAME, SENOR_NAME)
                        .queryParam(SensorDataBucketHandler.DATE_FROM_PARAM, boundaryStartDateForLatestBucket)
                        .queryParam(SensorDataBucketHandler.DATE_TO_PARAM, boundaryStartDateForLatestBucket).build())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(SensorDataBucketDTO.class).value(data -> {
                    assertThat(data.size()).isEqualTo(1);
                    SensorDataBucketDTO latestBucket = data.get(0);

                    assertThat(latestBucket.sensorName()).isEqualTo(SENOR_NAME);
                    assertThat(latestBucket.unitOfMeasureName()).isEqualTo(UNIT_OF_MEASURE_NAME);
                    assertThat(latestBucket.unitOfMeasureShortcut()).isEqualTo(UNIT_OF_MEASURE_SHORTCUT);
                    assertThat(latestBucket.startDate()).isEqualTo(boundaryStartDateForLatestBucket);
                    assertThat(latestBucket.endDate()).isEqualTo(boundaryEndDateForLatestBucket);
                    assertThat(latestBucket.transactionsCount()).isEqualTo(1);
                    assertThat(latestBucket.summarizedValue()).isEqualTo(VALUE);

                    List<SensorData> dataListForLatestBucket = latestBucket.sensorDataList();
                    assertThat(dataListForLatestBucket.size()).isEqualTo(1);

                    SensorData firstDataFromLatestBucket = dataListForLatestBucket.get(0);
                    assertThat(firstDataFromLatestBucket.getValue()).isEqualTo(VALUE);
                    assertThat(firstDataFromLatestBucket.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromLatestBucket.getReadingDate()).isEqualTo(readingDateForLatestBucket);
                });
    }

    private void verifyThatSensorDataBucketHasTwoEntries() {
        List<SensorDataBucket> sensorDataBuckets = sensorDataBucketRepo.findAll().collectList().block();
        assertThat(sensorDataBuckets).isNotNull();
        assertThat(sensorDataBuckets.size()).isEqualTo(2);
    }

}