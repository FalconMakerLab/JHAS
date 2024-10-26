package com.falcon.jhas.service;

import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataBucketDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface SensorDataBucketService {

    /**
     * Method for save single sensor read in bucked. Bucket is calculated by system based on <i>readingDate</i>. <br/>
     * Single bucket has 1 hour range. One bucket (aggregation) could contain <i>n</i> sensed data. <br/>
     * All sensed values are summarized and contained in <i>summarizedValue</i> parameter. <br/>
     * The count of summarized values is stored inside <i>transactionCount</i> property to allow fast data processing. <br/>
     * For example: <i>Average = summarizedValue / transactionsCount</i>
     * @param dataFromSensorDTO DTO that contain all data needed to persist sensed value inside new or updated bucket.
     * @return Newly created or updated SensorDataBucketDTO
     */
    Mono<SensorDataBucketDTO> saveToBucket(DataFromSensorDTO dataFromSensorDTO);

    /**
     * Method will search for buckets by specified start and end dates.
     * @param sensorName represents name of the sensor.
     * @param uomShort represents shortcut for the union of measure. This data is needed, because some sensors can represent
     *                 two unit types. For example: temperature and humidity.
     * @param startDate represents start range from search query. All buckets with startDate greater than or equal to
     *                  this property will be returned.
     * @param endDate represents end range from search query. All buckets with startDate less than or equal to
     *                this property will be returned.
     * @return List of buckets sorted by startDate in descending order (from latest to oldest).
     */
    Flux<SensorDataBucketDTO> getData(String sensorName, String uomShort, Instant startDate, Instant endDate);

}
