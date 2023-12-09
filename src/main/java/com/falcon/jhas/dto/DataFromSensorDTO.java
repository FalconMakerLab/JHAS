package com.falcon.jhas.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record DataFromSensorDTO(String sensorId, String unitOfMeasureId, Instant readingDate, BigDecimal value) {
}
