package com.falcon.jhas.bootstrap;

import com.falcon.jhas.domain.Sensor;
import com.falcon.jhas.repository.SensorDataBucketRepo;
import com.falcon.jhas.repository.SensorRepo;
import com.falcon.jhas.repository.UnitOfMeasureRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DataInitializer implements ApplicationListener<ContextRefreshedEvent> {

    private final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final SensorRepo sensorRepo;
    private final UnitOfMeasureRepo unitOfMeasureRepo;
    private final SensorDataBucketRepo sensorDataBucketRepo;

    public DataInitializer(SensorRepo sensorRepo, UnitOfMeasureRepo unitOfMeasureRepo,
                           SensorDataBucketRepo sensorDataBucketRepo) {
        this.sensorRepo = sensorRepo;
        this.unitOfMeasureRepo = unitOfMeasureRepo;
        this.sensorDataBucketRepo = sensorDataBucketRepo;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        seedDataIfNeeded();
    }

    private void seedDataIfNeeded() {
        log.info("Request for seed data if needed");
        Sensor newSensor = new Sensor();
        newSensor.setName("My first sensor");
        newSensor.setDescription("Sensor desc");
        newSensor.setLastSeen(Instant.now());
        newSensor.setCreationDate(Instant.now());
        sensorRepo.save(newSensor).subscribe(savedSensor -> log.info("Saved sensor: {}", savedSensor));
    }
}
