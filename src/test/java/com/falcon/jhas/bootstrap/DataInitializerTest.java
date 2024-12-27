package com.falcon.jhas.bootstrap;

import com.falcon.jhas.domain.UnitOfMeasure;
import com.falcon.jhas.service.SensorDataBucketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.*;

class DataInitializerTest {

    private ReactiveMongoTemplate reactiveMongoTemplateMock;
    private DataInitializer dataInitializer;
    private SensorDataBucketService sensorDataBucketServiceMock;

    @BeforeEach
    public void setUp() {
        reactiveMongoTemplateMock = Mockito.mock(ReactiveMongoTemplate.class);
        sensorDataBucketServiceMock = Mockito.mock(SensorDataBucketService.class);
        dataInitializer = new DataInitializer(reactiveMongoTemplateMock, sensorDataBucketServiceMock);

        Mockito.clearInvocations(reactiveMongoTemplateMock);
    }

    @Test
    public void onApplicationEventWhenWeMustSeedData() {
        Mockito.doReturn(Mono.empty()).when(reactiveMongoTemplateMock).findOne(any(), any());
        Mockito.doReturn(Flux.just(DataInitializer.getBaseUnitOfMeasures()))
                .when(reactiveMongoTemplateMock).insertAll(anyCollection());

        dataInitializer.onApplicationEvent(null);

        Mockito.verify(reactiveMongoTemplateMock, Mockito.times(1))
                .findOne(eq(new Query()), eq(UnitOfMeasure.class));
        Mockito.verify(reactiveMongoTemplateMock, Mockito.times(1))
                .insertAll(eq(DataInitializer.getBaseUnitOfMeasures()));
    }

    @Test
    public void onApplicationEventWhenWeMustSkipSeedData() {
        Mockito.doReturn(Mono.just(UnitOfMeasure.createBaseObject("Test", "T")))
                .when(reactiveMongoTemplateMock).findOne(any(), any());
        Mockito.doReturn(Flux.just(DataInitializer.getBaseUnitOfMeasures())).when(reactiveMongoTemplateMock).insertAll(anyCollection());

        dataInitializer.onApplicationEvent(null);

        Mockito.verify(reactiveMongoTemplateMock, Mockito.times(1))
                .findOne(eq(new Query()), eq(UnitOfMeasure.class));
        Mockito.verify(reactiveMongoTemplateMock, Mockito.times(0))
                .insertAll(anyCollection());
    }
}