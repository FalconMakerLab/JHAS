package com.falcon.jhas.integration.web;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.dto.SensorForReturnDTO;
import com.falcon.jhas.repository.SensorRepo;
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

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SensorControllerIntegrationTest {

    private static final String API_ENDPOINT = "/api/sensors";

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private SensorRepo sensorRepo;

    @BeforeEach
    public void beforeEach() {
        sensorRepo.deleteAll().block();
    }

    @Test
    void getFirstSensorsPage() {
        final String firstSensorName = "First Sensor";
        final String firstSensorDesc = "First sensorDescription";
        Sensor firstSensor = Sensor.create(firstSensorName, firstSensorDesc);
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
                });
    }

    @Test
    void getSecondSensorsPage() {
        final String firstSensorName = "First Sensor";
        final String firstSensorDesc = "First sensorDescription";
        Sensor firstSensor = Sensor.create(firstSensorName, firstSensorDesc);


        final String secondSensorName = "Second Sensor";
        final String secondSensorDesc = "Second sensorDescription";
        Sensor secondSensor = Sensor.create(secondSensorName, secondSensorDesc);

        List.of(firstSensor, secondSensor).forEach(sensor -> sensorRepo.save(sensor).block());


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
                    assertThat(list.get(0).name()).isEqualTo(secondSensorName);
                    assertThat(list.get(0).description()).isEqualTo(secondSensorDesc);
                });
    }
}
