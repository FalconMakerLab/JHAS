package com.falcon.jhas.dto;

import com.falcon.jhas.config.Constants;
import com.falcon.jhas.domain.SensorData;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public record SensorDataSheetDTO(BoundaryDTO boundary, Integer transactionsCount, BigDecimal summarizedValue, BigDecimal averageOfReadings,
                                 List<SensorData> sensorDataList) {

    public static SensorDataSheetDTO createForSave(BoundaryDTO boundary, DataFromSensorDTO dataFromSensorDTO) {
        List<SensorData> sensorDataList = new ArrayList<>();
        sensorDataList.add(SensorData.create(dataFromSensorDTO.value(), dataFromSensorDTO.readingDate()));
        return new SensorDataSheetDTO(boundary, 1, dataFromSensorDTO.value(), dataFromSensorDTO.value(), sensorDataList);
    }

    public static SensorDataSheetDTO createForSave(BoundaryDTO boundary, List<DataFromSensorDTO> dataFromSensorDTO) {
        return dataFromSensorDTO.stream().map(dataFromSensor ->
                SensorData.create(dataFromSensor.value(), dataFromSensor.readingDate()))
                .collect(Collectors.collectingAndThen(Collectors.toList(), sensorDataAsList -> {
                    BigDecimal summarizedValue = sensorDataAsList.stream().map(SensorData::getValue)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal averageOfReadings = summarizedValue.divide(BigDecimal.valueOf(sensorDataAsList.size()), Constants.ROUNDING_MODE)
                            .setScale(Constants.BIG_DEC_SCALE, Constants.ROUNDING_MODE);
                    return new SensorDataSheetDTO(boundary, sensorDataAsList.size(), summarizedValue, averageOfReadings, sensorDataAsList);
                }));
    }

    public static SensorDataSheetDTO createForUpdate(Integer transactionsCount, BigDecimal summarizedValue,
                                                     List<SensorData> sensorDataList) {
        BigDecimal averageOfReadings = summarizedValue.divide(BigDecimal.valueOf(transactionsCount), Constants.ROUNDING_MODE)
                .setScale(Constants.BIG_DEC_SCALE, Constants.ROUNDING_MODE);
        return new SensorDataSheetDTO(null, transactionsCount, summarizedValue, averageOfReadings, sensorDataList);
    }
}
