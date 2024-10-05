package com.falcon.jhas.dto;

import com.falcon.jhas.domain.enumeration.SensorType;

public record SensorForSaveDTO(String name, String description, SensorType sensorType) {
}
