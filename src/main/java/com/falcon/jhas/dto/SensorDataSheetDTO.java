package com.falcon.jhas.dto;

import com.falcon.jhas.domain.SensorData;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public record SensorDataSheetDTO(BoundaryDTO boundary, Integer transactionsCount, BigDecimal summarizedValue,
                                 List<SensorData> sensorDataList) {

    public static SensorDataSheetDTO createForSave(BoundaryDTO boundary, DataFromSensorDTO dataFromSensorDTO) {
        List<SensorData> sensorDataList = new ArrayList<>();
        sensorDataList.add(SensorData.create(dataFromSensorDTO.value(), dataFromSensorDTO.readingDate()));
        return new SensorDataSheetDTO(boundary, 1, dataFromSensorDTO.value(), sensorDataList);
    }

    public static SensorDataSheetDTO createForUpdate(Integer transactionsCount, BigDecimal summarizedValue,
                                                     List<SensorData> sensorDataList) {
        return new SensorDataSheetDTO(null, transactionsCount, summarizedValue, sensorDataList);
    }
}
