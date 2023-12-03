package com.falcon.jhas.service.impl;

import com.falcon.jhas.domain.UnitOfMeasure;
import com.falcon.jhas.dto.UnitOfMeasureDTO;
import com.falcon.jhas.repository.UnitOfMeasureRepo;
import com.falcon.jhas.service.UnitOfMeasureService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;

class UnitOfMeasureServiceImplTest {

    public static final String NAME = "pounds";
    public static final String SHORT_NAME = "f";
    public static final String DESCRIPTION = "heavy metal";

    private UnitOfMeasureRepo unitOfMeasureRepoMock;

    private UnitOfMeasureService unitOfMeasureService;

    @BeforeEach
    void setUp() {
        unitOfMeasureRepoMock = Mockito.mock(UnitOfMeasureRepo.class);
        unitOfMeasureService = new UnitOfMeasureServiceImpl(unitOfMeasureRepoMock);
        Mockito.clearInvocations(unitOfMeasureRepoMock);
    }

    @Test
    void saveWithSuccess() {
        // GIVEN
        UnitOfMeasureDTO unit = new UnitOfMeasureDTO(NAME, SHORT_NAME, DESCRIPTION);
        UnitOfMeasure unitEntity = UnitOfMeasure.from(unit);
        Mockito.doReturn(Mono.just(unitEntity)).when(unitOfMeasureRepoMock).save(any());

        // WHEN
        Mono<UnitOfMeasureDTO> result = unitOfMeasureService.save(unit);

        // THEN
        Mockito.verify(unitOfMeasureRepoMock, Mockito.times(1)).save(unitEntity);
        StepVerifier.create(result)
                .expectNext(unit)
                .verifyComplete();
    }

    @Test
    void saveWithError() {
        // GIVEN
        UnitOfMeasureDTO unit = new UnitOfMeasureDTO(NAME, SHORT_NAME, DESCRIPTION);
        UnitOfMeasure unitEntity = UnitOfMeasure.from(unit);
        Mockito.doReturn(Mono.error(new RuntimeException("Bad data"))).when(unitOfMeasureRepoMock).save(any());

        // WHEN
        Mono<UnitOfMeasureDTO> result = unitOfMeasureService.save(unit);

        // THEN
        Mockito.verify(unitOfMeasureRepoMock, Mockito.times(1)).save(unitEntity);
        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    void deleteWithSuccess() {
        // GIVEN
        UnitOfMeasureDTO unit = new UnitOfMeasureDTO(NAME, SHORT_NAME, DESCRIPTION);
        UnitOfMeasure unitEntity = UnitOfMeasure.from(unit);
        Mockito.doReturn(Mono.empty()).when(unitOfMeasureRepoMock).delete(any());

        // WHEN
        Mono<Void> result = unitOfMeasureService.delete(unit);

        // THEN
        Mockito.verify(unitOfMeasureRepoMock, Mockito.times(1)).delete(unitEntity);
        StepVerifier.create(result)
                .verifyComplete();
    }

    @Test
    void deleteError() {
        // GIVEN
        UnitOfMeasureDTO unit = new UnitOfMeasureDTO(NAME, SHORT_NAME, DESCRIPTION);
        UnitOfMeasure unitEntity = UnitOfMeasure.from(unit);
        Mockito.doReturn(Mono.error(new RuntimeException("Bad data"))).when(unitOfMeasureRepoMock).delete(any());

        // WHEN
        Mono<Void> result = unitOfMeasureService.delete(unit);

        // THEN
        Mockito.verify(unitOfMeasureRepoMock, Mockito.times(1)).delete(unitEntity);
        StepVerifier.create(result)
                .verifyError(RuntimeException.class);
    }
}