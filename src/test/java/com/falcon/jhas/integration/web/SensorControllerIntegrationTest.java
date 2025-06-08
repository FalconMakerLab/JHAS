package com.falcon.jhas.integration.web;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.domain.SensorAction;
import com.falcon.jhas.domain.enumeration.SensorType;
import com.falcon.jhas.dto.SensorActionForReturnDTO;
import com.falcon.jhas.dto.SensorForReturnDTO;
import com.falcon.jhas.dto.SensorForSaveDTO;
import com.falcon.jhas.integration.AbstractMongoContainerTest;
import com.falcon.jhas.repository.SensorActionRepo;
import com.falcon.jhas.repository.SensorRepo;
import com.falcon.jhas.service.factory.SensorFactory;
import com.falcon.jhas.util.InstantUtil;
import com.falcon.jhas.util.SensorUtil;
import com.falcon.jhas.web.util.PaginationUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SensorControllerIntegrationTest extends AbstractMongoContainerTest {

    private static final String API_ENDPOINT = "/api/sensors";

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private SensorRepo sensorRepo;

    @Autowired
    private SensorActionRepo sensorActionRepo;

    @BeforeEach
    public void beforeEach() {
        sensorRepo.deleteAll().block();
    }

    @Test
    void updateSensor() {
        final Instant nowTime = Instant.now();
        final Instant yesterday = nowTime.minus(1, ChronoUnit.DAYS);
        final String name = "Temperature or Humidity";
        final String description = "Basement";
        final String updatedDescription = "Room";
        final SensorType sensorType = SensorType.READ;

        Sensor sensorBeforeSave = Sensor.builder().name(name).description(description).creationDate(yesterday)
                .lastSeen(yesterday).sensorType(sensorType).build();
        sensorRepo.save(sensorBeforeSave).block();

        SensorForSaveDTO sensorForUpdate = SensorForSaveDTO.createBase(name, updatedDescription, sensorType);

        webTestClient.put().uri(uriBuilder -> uriBuilder.path(API_ENDPOINT).build())
                .accept(MediaType.APPLICATION_JSON)
                .body(Mono.just(sensorForUpdate), SensorForSaveDTO.class)
                .exchange().expectStatus().isOk()
                .expectBody(SensorForReturnDTO.class).value(sensor -> {
                    assertThat(sensor.name()).isEqualTo(name);
                    assertThat(sensor.description()).isEqualTo(updatedDescription);
                    assertThat(sensor.sensorType()).isEqualTo(sensorType);
                    assertThat(InstantUtil.isEqualToTheMillis(sensor.creationDate(), yesterday)).isTrue();
                    assertThat(InstantUtil.isEqualToTheMillis(sensor.lastSeen(), yesterday)).isTrue();
                });

        List<Sensor> sensorsList = sensorRepo.findAll().collectList().block();
        assert sensorsList != null;
        assertThat(sensorsList.size()).isEqualTo(1);
        Sensor sensor = sensorsList.get(0);
        assertThat(sensor.getName()).isEqualTo(name);
        assertThat(sensor.getDescription()).isEqualTo(updatedDescription);
        assertThat(InstantUtil.isEqualToTheMillis(sensor.getCreationDate(), yesterday)).isTrue();
        assertThat(InstantUtil.isEqualToTheMillis(sensor.getLastSeen(), yesterday)).isTrue();
    }

    @Test
    void createNewSensor() {
        final String name = "Humidity";
        final String description = "Room";
        final SensorType sensorType = SensorType.READ;
        SensorForSaveDTO sensorForSaveDTO = SensorForSaveDTO.createBase(name, description, sensorType);

        webTestClient.post().uri(uriBuilder -> uriBuilder.path(API_ENDPOINT).build())
                .accept(MediaType.APPLICATION_JSON)
                .body(Mono.just(sensorForSaveDTO), SensorForSaveDTO.class)
                .exchange().expectStatus().isCreated()
                .expectBody(SensorForReturnDTO.class).value(sensor -> {
                    assertThat(sensor.name()).isEqualTo(name);
                    assertThat(sensor.description()).isEqualTo(description);
                    assertThat(sensor.sensorType()).isEqualTo(sensorType);
                    assertThat(InstantUtil.isEqualToTheMinuteToNow(sensor.creationDate())).isTrue();
                });

        List<Sensor> sensorsList = sensorRepo.findAll().collectList().block();
        assert sensorsList != null;
        assertThat(sensorsList.size()).isEqualTo(1);
        Sensor sensor = sensorsList.get(0);
        assertThat(sensor.getName()).isEqualTo(name);
        assertThat(sensor.getDescription()).isEqualTo(description);
        assertThat(InstantUtil.isEqualToTheMinuteToNow(sensor.getCreationDate())).isTrue();
    }

    @Test
    void getFirstSensorsPage() {
        final String firstSensorName = "First Sensor";
        final String firstSensorDesc = "First sensorDescription";
        final SensorType firstSensorType = SensorType.READ;
        Sensor firstSensor = SensorFactory.create(firstSensorName, firstSensorDesc, firstSensorType);
        List<Sensor> sensorsForSave = new ArrayList<>();
        sensorsForSave.add(firstSensor);
        sensorsForSave.addAll(SensorUtil.createMultiple(299));
        sensorsForSave.forEach(sensor -> sensorRepo.save(sensor).block());

        webTestClient
                .get().uri(uriBuilder -> uriBuilder.path(API_ENDPOINT)
                        .queryParam(PaginationUtil.PAGE_PARAM, 0)
                        .queryParam(PaginationUtil.PAGE_SIZE_PARAM, 30).build())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals(PaginationUtil.PAGE_NUMBER_HEADER, 0)
                .expectHeader().valueEquals(PaginationUtil.PAGE_COUNT_HEADER, 10)
                .expectHeader().valueEquals(PaginationUtil.TOTAL_SIZE_HEADER, 300)
                .expectBodyList(SensorForReturnDTO.class).value(list -> {
                    assertThat(list.size()).isEqualTo(30);
                    assertThat(list.get(0).name()).isEqualTo(firstSensorName);
                    assertThat(list.get(0).description()).isEqualTo(firstSensorDesc);
                    assertThat(list.get(0).sensorType()).isEqualTo(firstSensorType);
                });
    }

    @Test
    void getSecondSensorsPage() {
        final String firstSensorName = "First Sensor";
        final String firstSensorDesc = "First sensorDescription";
        final SensorType firstSensorType = SensorType.READ;
        final Instant lastSeen = Instant.now();
        final String firstSensorLastData = "12.123";
        Sensor firstSensor = Sensor.builder().name(firstSensorName).description(firstSensorDesc)
                .sensorType(firstSensorType).lastSeen(lastSeen).lastData(firstSensorLastData)
                .build();

        final String secondSensorName = "Second Sensor";
        final String secondSensorDesc = "Second sensorDescription";
        final SensorType secondSensorType = SensorType.ACTION;
        final String secondSensorLastData = "ON";
        Sensor secondSensor = Sensor.builder().name(secondSensorName).description(secondSensorDesc)
                .sensorType(secondSensorType).lastSeen(lastSeen).lastData(secondSensorLastData)
                .build();

        List.of(firstSensor, secondSensor).forEach(sensor -> sensorRepo.save(sensor).block());

        SensorAction action = SensorActionControllerIntegrationTest
                .createSensorAction(secondSensorName, sensorActionRepo);

        webTestClient
                .get().uri(uriBuilder -> uriBuilder.path(API_ENDPOINT)
                        .queryParam(PaginationUtil.PAGE_PARAM, 1)
                        .queryParam(PaginationUtil.PAGE_SIZE_PARAM, 1).build())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals(PaginationUtil.PAGE_NUMBER_HEADER, 1)
                .expectHeader().valueEquals(PaginationUtil.PAGE_COUNT_HEADER, 2)
                .expectHeader().valueEquals(PaginationUtil.TOTAL_SIZE_HEADER, 2)
                .expectBodyList(SensorForReturnDTO.class).value(list -> {
                    assertThat(list.size()).isEqualTo(1);
                    SensorForReturnDTO sensorForReturnDTO = list.get(0);
                    assertThat(sensorForReturnDTO.name()).isEqualTo(secondSensorName);
                    assertThat(sensorForReturnDTO.description()).isEqualTo(secondSensorDesc);
                    assertThat(sensorForReturnDTO.sensorType()).isEqualTo(secondSensorType);
                    InstantUtil.isEqualToTheMillis(sensorForReturnDTO.lastSeen(), lastSeen);
                    assertThat(sensorForReturnDTO.lastData()).isEqualTo(secondSensorLastData);

                    List<SensorActionForReturnDTO> actions = sensorForReturnDTO.sensorActions();
                    assertThat(actions.size()).isEqualTo(1);
                    SensorActionForReturnDTO actionForReturnDTO = actions.get(0);
                    assertThat(actionForReturnDTO.sensorName()).isEqualTo(secondSensorName);
                    assertThat(actionForReturnDTO.action()).isEqualTo(action.getAction());
                    assertThat(actionForReturnDTO.id()).isEqualTo(action.getId());
                    assertThat(actionForReturnDTO.requestType()).isEqualTo(action.getRequestType());
                    assertThat(actionForReturnDTO.headers()).isEqualTo(action.getHeaders());
                    assertThat(actionForReturnDTO.query()).isEqualTo(action.getQuery());
                });
    }
}
