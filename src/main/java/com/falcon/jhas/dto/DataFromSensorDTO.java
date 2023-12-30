package com.falcon.jhas.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record DataFromSensorDTO(String sensorName, String unitOfMeasureName, String unitOfMeasureShortcut, Instant readingDate, BigDecimal value) {
}
