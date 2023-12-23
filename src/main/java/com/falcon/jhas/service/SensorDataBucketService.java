package com.falcon.jhas.service;

import com.falcon.jhas.dto.DataFromSensorDTO;

public interface SensorDataBucketService {

    void saveToBucket(DataFromSensorDTO dataFromSensorDTO);
}
