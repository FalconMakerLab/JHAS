package com.falcon.jhas.integration.web;

import com.falcon.jhas.domain.SensorData;
import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataBucketDTO;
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
        String senorName = "custom sensor";
        String unitOfMeasureName= "Celsius";
        String unitOfMeasureShortcut = "C";
        Instant readingDate = Instant.parse("2023-12-30T06:11:00.00Z");
        BigDecimal value = BigDecimal.valueOf(22.3);

        DataFromSensorDTO dataFromSensor = new DataFromSensorDTO(
                senorName, unitOfMeasureName, unitOfMeasureShortcut, readingDate, value
        );

        webTestClient
                .post().uri(API_ENDPOINT)
                .accept(MediaType.APPLICATION_JSON)
                .body(Mono.just(dataFromSensor), DataFromSensorDTO.class)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SensorDataBucketDTO.class).value(data -> {
                    assertThat(data.sensorName()).isEqualTo(senorName);
                    assertThat(data.unitOfMeasureName()).isEqualTo(unitOfMeasureName);
                    assertThat(data.unitOfMeasureShortcut()).isEqualTo(unitOfMeasureShortcut);
                    assertThat(data.transactionsCount()).isEqualTo(1);
                    assertThat(data.summarizedValue()).isEqualTo(value);
                    assertThat(data.startDate()).isEqualTo(Instant.parse("2023-12-30T06:00:00.00Z"));
                    assertThat(data.endDate()).isEqualTo(Instant.parse("2023-12-30T06:59:59.999Z"));

                    List<SensorData> dataList = data.sensorDataList();
                    SensorData firstDataFromList = dataList.get(0);
                    assertThat(firstDataFromList.getValue()).isEqualTo(value);
                    assertThat(firstDataFromList.getDateOfSave().truncatedTo(ChronoUnit.MINUTES))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
                    assertThat(firstDataFromList.getReadingDate()).isEqualTo(readingDate);
                });
    }

}