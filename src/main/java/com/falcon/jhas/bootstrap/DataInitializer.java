package com.falcon.jhas.bootstrap;

import com.falcon.jhas.config.AppConfig;
import com.falcon.jhas.config.Constants;
import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.domain.SensorDataBucket;
import com.falcon.jhas.domain.UnitOfMeasure;
import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataBucketDTO;
import com.falcon.jhas.service.SensorDataBucketService;
import com.falcon.jhas.service.factory.SensorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

@ComponentScan(basePackages = {AppConfig.BASE_PACKAGE})
@Component
@Profile("dev")
public class DataInitializer implements ApplicationListener<ContextRefreshedEvent> {

    private final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    public static final Short TEMPERATURE_KEY = 0;
    public static final Short HUMIDITY_KEY = 1;


    private final ReactiveMongoTemplate reactiveMongoTemplate;
    private final SensorDataBucketService sensorDataBucketService;

    public DataInitializer(ReactiveMongoTemplate reactiveMongoTemplate, SensorDataBucketService sensorDataBucketService) {
        this.reactiveMongoTemplate = reactiveMongoTemplate;
        this.sensorDataBucketService = sensorDataBucketService;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        seedDataIfNeeded();
    }

    private void seedDataIfNeeded() {
        log.info("Request for seed data if needed");
        getOrCreateUnitOfMeasures().zipWith(getOrCreateTheSensors())
                .flatMapMany(tuple -> {
                    Map<Short, UnitOfMeasure> unitsMap = tuple.getT1();
                    Map<Short, Sensor> sensorsMap = tuple.getT2();
                    return Flux.fromIterable(sensorsMap.entrySet())
                            .flatMap(sensorEntry -> {
                                Sensor sensor = sensorEntry.getValue();
                                UnitOfMeasure uom = unitsMap.get(sensorEntry.getKey());
                                if (uom != null) {
                                    return addSensorDataIfMissingForCurrentDay(sensor, uom);
                                } else {
                                    return Flux.empty();
                                }
                            });
                }).subscribe(
                        sensorDataBucketDTO -> log.debug("Created Bucket: {}", sensorDataBucketDTO),
                        error -> log.error("Error occurred while seeding data", error),
                        () -> log.debug("Seeding data completed successfully.")
                );
    }

    private Mono<Map<Short, Sensor>> getOrCreateTheSensors() {
        log.debug("Request for get or create the sensors.");
       return reactiveMongoTemplate.findOne(new Query(), Sensor.class).log().flux()
                .switchIfEmpty(Flux.defer(() -> reactiveMongoTemplate.insertAll(getBaseSensors())))
               .collectMap(sensor -> {
                   if (Objects.equals(sensor.getName(), "Humidity")) {
                       return HUMIDITY_KEY;
                   } else {
                       return TEMPERATURE_KEY;
                   }
               }, sensor -> sensor, HashMap::new)
                .log();
    }

    private Mono<Map<Short, UnitOfMeasure>> getOrCreateUnitOfMeasures() {
        log.debug("Request for get or create unit of measures");
        return reactiveMongoTemplate.findOne(new Query(), UnitOfMeasure.class).log()
                .flux().switchIfEmpty(Flux.defer(() -> reactiveMongoTemplate.insertAll(getBaseUnitOfMeasures())))
                .collectMap(uom -> {
                    if (Objects.equals(uom.getShortcut(), "%")) {
                        return HUMIDITY_KEY;
                    } else {
                        return TEMPERATURE_KEY;
                    }
                }, uom -> uom, HashMap::new).log();
    }

    private Flux<SensorDataBucketDTO> addSensorDataIfMissingForCurrentDay(Sensor sensor, UnitOfMeasure unitOfMeasure) {
        log.debug("Request for add the sensor data bucket for current day.");
        Query query = new Query();
        query.addCriteria(Criteria.where("endDate").gt(Instant.now().minus(5, ChronoUnit.HOURS)));
        return reactiveMongoTemplate.find(query, SensorDataBucket.class).log()
                .map(SensorDataBucketDTO::from)
                .switchIfEmpty(Flux.defer(() -> createSensorDataBucket(sensor, unitOfMeasure)));
    }

    private Flux<SensorDataBucketDTO> createSensorDataBucket(final Sensor sensor, final UnitOfMeasure unit) {
        Instant currentMoment = Instant.now();
        return Flux.fromStream(Stream.of(
                currentMoment.minus(5, ChronoUnit.HOURS),
                currentMoment.minus(4, ChronoUnit.HOURS),
                currentMoment.minus(3, ChronoUnit.HOURS),
                currentMoment.minus(2, ChronoUnit.HOURS),
                currentMoment.minus(1, ChronoUnit.HOURS),
                currentMoment
        ))
                .flatMap(time -> Flux.range(0, 300).map(val -> time.plus(val, ChronoUnit.SECONDS)))
                .map(readingDate -> new DataFromSensorDTO(
                        sensor.getName(), unit.getName(), unit.getShortcut(), readingDate,
                        generateRandomSensorData()
                ))
                .flatMap(sensorDataBucketService::saveToBucket);
    }

    private static BigDecimal generateRandomSensorData() {
        double value = ThreadLocalRandom.current().nextDouble(19.0, 25.0);
        return BigDecimal.valueOf(value).setScale(Constants.BIG_DEC_SCALE, Constants.ROUNDING_MODE);
    }

    public static List<UnitOfMeasure> getBaseUnitOfMeasures() {
        return List.of(
                UnitOfMeasure.createBaseObject("Celsius", "C"),
                UnitOfMeasure.createBaseObject("Percent", "%")
        );
    }

    public static List<Sensor> getBaseSensors() {
        return List.of(
                SensorFactory.create("Temperature"),
                SensorFactory.create("Humidity")
        );
    }
}
