package com.falcon.jhas.web;

import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataBucketDTO;
import com.falcon.jhas.service.SensorDataBucketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/sensor-data-bucket")
public class SensorDataBucketController {
    private final Logger log = LoggerFactory.getLogger(SensorDataBucketController.class);

    private final SensorDataBucketService sensorDataBucketService;

    public SensorDataBucketController(SensorDataBucketService sensorDataBucketService) {
        this.sensorDataBucketService = sensorDataBucketService;
    }

    @PostMapping
    public Mono<ResponseEntity<SensorDataBucketDTO>> addData(@RequestBody DataFromSensorDTO dataFromSensorDTO) {
        log.debug("Request for add data to sensor data bucket {}", dataFromSensorDTO);
        Mono<SensorDataBucketDTO> sensorDataBucket = sensorDataBucketService.saveToBucket(dataFromSensorDTO);
        return sensorDataBucket.map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
