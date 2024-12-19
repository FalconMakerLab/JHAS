package com.falcon.jhas.bootstrap;

import com.falcon.jhas.config.AppConfig;
import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.domain.UnitOfMeasure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;

@ComponentScan(basePackages = {AppConfig.BASE_PACKAGE})
@Component
@Profile("dev")
public class DataInitializer implements ApplicationListener<ContextRefreshedEvent> {

    private final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ReactiveMongoTemplate reactiveMongoTemplate;

    public DataInitializer(ReactiveMongoTemplate reactiveMongoTemplate) {
        this.reactiveMongoTemplate = reactiveMongoTemplate;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        seedDataIfNeeded();
    }

    private void seedDataIfNeeded() {
        log.info("Request for seed data if needed");
        Query query = new Query();
        reactiveMongoTemplate.findOne(query, UnitOfMeasure.class).log().flux()
                .switchIfEmpty(Flux.defer(() -> reactiveMongoTemplate.insertAll(getBaseUnitOfMeasures())))
                .log().subscribe();

        reactiveMongoTemplate.findOne(query, Sensor.class).log().flux()
                .switchIfEmpty(Flux.defer(() -> reactiveMongoTemplate.insert(Sensor.create("Temperature - room"))))
                .log().subscribe();
    }

    public static List<UnitOfMeasure> getBaseUnitOfMeasures() {
        return List.of(
                UnitOfMeasure.createBaseObject("Celsius", "C"),
                UnitOfMeasure.createBaseObject("Fahrenheit", "F"),
                UnitOfMeasure.createBaseObject("Percent", "%")
        );
    }
}
