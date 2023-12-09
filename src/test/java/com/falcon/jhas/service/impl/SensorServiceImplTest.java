package com.falcon.jhas.service.impl;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.dto.SensorForReturnDTO;
import com.falcon.jhas.dto.SensorForSaveDTO;
import com.falcon.jhas.repository.SensorRepo;
import com.falcon.jhas.service.SensorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class SensorServiceImplTest {

    private static final String NAME = "sensorX";

    private static final String DESCRIPTION = "sensorDesc";

    private Sensor defaultSensor;

    private SensorRepo sensorRepoMock;

    private SensorService sensorService;

    private final ArgumentCaptor<Sensor> sensorForSaveCaptor = ArgumentCaptor.forClass(Sensor.class);

    @BeforeEach
    void setUp() {
        sensorRepoMock = Mockito.mock(SensorRepo.class);
        sensorService = new SensorServiceImpl(sensorRepoMock);

        defaultSensor = Sensor.create(NAME, DESCRIPTION);
        Mockito.clearInvocations(sensorRepoMock);
    }

    @Test
    void saveForNewEntity() {
        // GIVEN
        Sensor expectedSensorForSave = Sensor.copy(defaultSensor);
        expectedSensorForSave.setCreationDate(Instant.now());

        Mockito.doReturn(Mono.empty()).when(sensorRepoMock).findById(anyString());
        Mockito.doReturn(Mono.just(expectedSensorForSave)).when(sensorRepoMock).save(any());

        // WHEN
        Mono<SensorForReturnDTO> sensorForReturnDTO = sensorService.save(new SensorForSaveDTO(NAME, DESCRIPTION));

        StepVerifier.create(sensorForReturnDTO)
                .expectNext(SensorForReturnDTO.from(expectedSensorForSave))
                .verifyComplete();

        // THEN
        verify(sensorRepoMock, times(1)).findById(eq(NAME));
        verify(sensorRepoMock, times(1)).save(sensorForSaveCaptor.capture());
        Sensor sensorForSave = sensorForSaveCaptor.getValue();
        assertThat(sensorForSave.getName()).isEqualTo(NAME);
        assertThat(sensorForSave.getDescription()).isEqualTo(DESCRIPTION);
        assertThat(sensorForSave.getLastSeen()).isNull();
        assertThat(sensorForSave.getCreationDate().truncatedTo(TimeUnit.MINUTES.toChronoUnit()))
                .isEqualTo(Instant.now().truncatedTo(TimeUnit.MINUTES.toChronoUnit()));

    }

    @Test
    void saveForExistingEntity() {
        // GIVEN
        Sensor expectedSensorForSave = Sensor.copy(defaultSensor);
        expectedSensorForSave.setCreationDate(Instant.now());

        Mockito.doReturn(Mono.just(defaultSensor)).when(sensorRepoMock).findById(anyString());
        Mockito.doReturn(Mono.just(expectedSensorForSave)).when(sensorRepoMock).save(any());

        // WHEN
        Mono<SensorForReturnDTO> sensorForReturnDTO = sensorService.save(new SensorForSaveDTO(NAME, DESCRIPTION));

        StepVerifier.create(sensorForReturnDTO)
                .expectNext(SensorForReturnDTO.from(defaultSensor))
                .verifyComplete();

        // THEN
        verify(sensorRepoMock, times(1)).findById(eq(NAME));
        verify(sensorRepoMock, times(0)).save(any());
    }

    @Test
    void saveWithError() {
        // GIVEN
        Sensor expectedSensorForSave = Sensor.copy(defaultSensor);
        expectedSensorForSave.setCreationDate(Instant.now());

        Mockito.doReturn(Mono.error(new RuntimeException("error"))).when(sensorRepoMock).findById(anyString());
        Mockito.doReturn(Mono.just(expectedSensorForSave)).when(sensorRepoMock).save(any());

        // WHEN
        Mono<SensorForReturnDTO> sensorForReturnDTO = sensorService.save(new SensorForSaveDTO(NAME, DESCRIPTION));

        StepVerifier.create(sensorForReturnDTO)
                .verifyError(RuntimeException.class);

        // THEN
        verify(sensorRepoMock, times(1)).findById(eq(NAME));
        verify(sensorRepoMock, times(0)).save(any());
    }

    @Test
    void saveWithErrorForFindMethod() {
        // GIVEN
        Sensor expectedSensorForSave = Sensor.copy(defaultSensor);
        expectedSensorForSave.setCreationDate(Instant.now());

        Mockito.doReturn(Mono.empty()).when(sensorRepoMock).findById(anyString());
        Mockito.doReturn(Mono.error(new RuntimeException("error"))).when(sensorRepoMock).save(any());

        // WHEN
        Mono<SensorForReturnDTO> sensorForReturnDTO = sensorService.save(new SensorForSaveDTO(NAME, DESCRIPTION));

        StepVerifier.create(sensorForReturnDTO)
                .verifyError(RuntimeException.class);

        // THEN
        verify(sensorRepoMock, times(1)).findById(eq(NAME));
        verify(sensorRepoMock, times(1)).save(any());
    }

    @Test
    void delete() {
        // GIVEN
        SensorForSaveDTO sensorForDelete = new SensorForSaveDTO(defaultSensor.getName(), defaultSensor.getDescription());
        Mockito.doReturn(Mono.empty()).when(sensorRepoMock).delete(any());

        // WHEN
        Mono<Void> result = sensorService.delete(sensorForDelete);

        // THEN
        Mockito.verify(sensorRepoMock, Mockito.times(1)).delete(Sensor.from(sensorForDelete));
        StepVerifier.create(result)
                .verifyComplete();
    }

    @Test
    void deleteWithError() {
        // GIVEN
        SensorForSaveDTO sensorForDelete = new SensorForSaveDTO(defaultSensor.getName(), defaultSensor.getDescription());
        Mockito.doReturn(Mono.error(new RuntimeException("error"))).when(sensorRepoMock).delete(any());

        // WHEN
        Mono<Void> result = sensorService.delete(sensorForDelete);

        // THEN
        Mockito.verify(sensorRepoMock, Mockito.times(1)).delete(Sensor.from(sensorForDelete));
        StepVerifier.create(result)
                .verifyError(RuntimeException.class);
    }

    @Test
    void updateLastSeenByCurrentTimeWhenSensorExists() {
        // GIVEN
        defaultSensor.setLastSeen(null);
        Mockito.doReturn(Mono.just(defaultSensor)).when(sensorRepoMock).findById(anyString());

        // WHEN
        Mono<SensorForReturnDTO> sensor = sensorService.updateLastSeenByCurrentTime(defaultSensor.getName());

        // THEN
        StepVerifier.create(sensor)
                .assertNext(sensorForReturnDTO -> {
                    assertThat(sensorForReturnDTO.name()).isEqualTo(defaultSensor.getName());
                    assertThat(sensorForReturnDTO.description()).isEqualTo(defaultSensor.getDescription());
                    assertThat(sensorForReturnDTO.creationDate()).isEqualTo(defaultSensor.getCreationDate());
                    assertThat(sensorForReturnDTO.lastSeen().truncatedTo(ChronoUnit.HOURS))
                            .isEqualTo(Instant.now().truncatedTo(ChronoUnit.HOURS));
                });

        Mockito.verify(sensorRepoMock, times(1)).findById(NAME);
    }

    @Test
    void updateLastSeenByCurrentTimeWhenSensorDoesNotExists() {
        // GIVEN
        defaultSensor.setLastSeen(null);
        Mockito.doReturn(Mono.empty()).when(sensorRepoMock).findById(anyString());

        // WHEN
        Mono<SensorForReturnDTO> sensor = sensorService.updateLastSeenByCurrentTime(defaultSensor.getName());

        // THEN
        StepVerifier.create(sensor)
                .verifyComplete();
    }

    @Test
    void updateLastSeenByCurrentTimeWithError() {
        // GIVEN
        defaultSensor.setLastSeen(null);
        Mockito.doReturn(Mono.error(new RuntimeException("error"))).when(sensorRepoMock).findById(anyString());

        // WHEN
        Mono<SensorForReturnDTO> sensor = sensorService.updateLastSeenByCurrentTime(defaultSensor.getName());

        // THEN
        StepVerifier.create(sensor)
                .verifyError(RuntimeException.class);
    }
}