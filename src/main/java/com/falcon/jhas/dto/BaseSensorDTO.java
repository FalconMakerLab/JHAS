package com.falcon.jhas.dto;

import com.falcon.jhas.domain.enumeration.SensorType;

public interface BaseSensorDTO  {
    String name();
    String description();
    SensorType sensorType();
}