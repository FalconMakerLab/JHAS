package com.falcon.jhas.integration;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.dto.SensorForReturnDTO;
import com.falcon.jhas.repository.SensorRepo;
import com.falcon.jhas.service.SensorService;
import com.falcon.jhas.service.impl.SensorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
class SensorServiceImplIntegrationTest {

    private static final String SENSOR_NAME = "Sensor1";

    @Autowired
    private SensorRepo sensorRepo;

    private SensorService sensorService;

    @BeforeEach
    public void beforeEach() {
        if (sensorService == null) {
            sensorService = new SensorServiceImpl(sensorRepo);
        }
    }

    @Test
    void updateLastSeenByCurrentTime() {
        Sensor sensor = Sensor.create(SENSOR_NAME);
        // block will hold main thread until publisher completes, subscribe will do this asynchronously
        sensorRepo.save(sensor).block();
        assertThat(sensor.getLastSeen()).isNull();

        SensorForReturnDTO sensorForReturnDTO = sensorService.updateLastSeenByCurrentTime(SENSOR_NAME).block();

        assertThat(sensorForReturnDTO).isNotNull();
        assertThat(sensorForReturnDTO.name()).isEqualTo(SENSOR_NAME);
        assertThat(sensorForReturnDTO.lastSeen().truncatedTo(ChronoUnit.MINUTES))
                .isEqualTo(Instant.now().truncatedTo(ChronoUnit.MINUTES));
    }
}