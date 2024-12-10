package com.falcon.jhas.domain;

import com.falcon.jhas.dto.DataFromSensorDTO;
import com.falcon.jhas.dto.SensorDataSheetDTO;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Field id will be provided by MongoDB _id mechanism.
 * According to DATAMONGO-2146 reactive repositories don't support @DocumentReference so references are stored as fields
 * and need to be retrieved manually.
 */
@Document("sensor_data_bucket")
public class SensorDataBucket {

    @Id
    private String id;

    private String sensorName;

    private String unitOfMeasureName;

    private String unitOfMeasureShortcut;

    private Instant startDate;

    private Instant endDate;

    private Integer transactionsCount;

    private BigDecimal summarizedValue;

    private BigDecimal averageOfReadings;

    private List<SensorData> sensorDataList;

    /**
     * Empty constructor must be added to avoid MappingException during JPA update operation.
     */
    public SensorDataBucket() {
    }

    private SensorDataBucket(String id, String sensorName, String unitName, String unitShortcut, Instant startDate, Instant endDate,
                             Integer transactionsCount, BigDecimal summarizedValue, BigDecimal averageOfReadings,
                             List<SensorData> sensorDataList) {
        this.id = id;
        this.sensorName = sensorName;
        this.unitOfMeasureShortcut = unitShortcut;
        this.unitOfMeasureName = unitName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.transactionsCount = transactionsCount;
        this.summarizedValue = summarizedValue;
        this.averageOfReadings =averageOfReadings;
        this.sensorDataList = sensorDataList;
    }

    /**
     * Method for the creation a new bucket for the sensor data. <br/>
     * @param dataFromSensor dto that contain core data for aggregation operation: <br/>
     *                       - sensorName <br/>
     *                       - unitOfMeasureName <br/>
     *                       - unitOfMeasureShortcut <br/>
     * @param sensorDataSheetDTO dto represents list of sensed parameter contained in sensorDataList wrapped by boundary
     *                           start and end date. All sensed values must be summarized and contained in <i>summarizedValue</i>
     *                           parameter. The count of summarized values must be stored inside <i>transactionCount</i> property
     *                           to allow fast data processing. <br/>
     *                           For example: <i>average = summarizedValue / transactionsCount</i>
     *
     * @return Entity ready for save operation.
     */
    public static SensorDataBucket createForSave(DataFromSensorDTO dataFromSensor, SensorDataSheetDTO sensorDataSheetDTO) {
        return new SensorDataBucket(
                null, dataFromSensor.sensorName(), dataFromSensor.unitOfMeasureName(), dataFromSensor.unitOfMeasureShortcut(),
                sensorDataSheetDTO.boundary().startDate(), sensorDataSheetDTO.boundary().endDate(),
                sensorDataSheetDTO.transactionsCount(), sensorDataSheetDTO.summarizedValue(), sensorDataSheetDTO.averageOfReadings(),
                sensorDataSheetDTO.sensorDataList()
        );
    }

    public static SensorDataBucket createForUpdate(SensorDataBucket old, SensorDataSheetDTO sensorDataSheet) {
        return new SensorDataBucket(
                old.getId(), old.getSensorName(), old.getUnitOfMeasureName(), old.getUnitOfMeasureShortcut(),
                old.getStartDate(), old.getEndDate(),
                sensorDataSheet.transactionsCount(), sensorDataSheet.summarizedValue(), sensorDataSheet.averageOfReadings(),
                sensorDataSheet.sensorDataList()
        );
    }

    public String getSensorName() {
        return sensorName;
    }

    public String getUnitOfMeasureName() {
        return unitOfMeasureName;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }

    public Integer getTransactionsCount() {
        return transactionsCount;
    }

    public BigDecimal getSummarizedValue() {
        return summarizedValue;
    }

    public List<SensorData> getSensorDataList() {
        return sensorDataList;
    }

    public String getId() {
        return id;
    }

    public String getUnitOfMeasureShortcut() {
        return unitOfMeasureShortcut;
    }

    public BigDecimal getAverageOfReadings() {
        return averageOfReadings;
    }

    @Override
    public String toString() {
        return "SensorDataBucket{" +
                "id='" + id + '\'' +
                ", sensorName='" + sensorName + '\'' +
                ", unitOfMeasureName='" + unitOfMeasureName + '\'' +
                ", unitOfMeasureShortcut='" + unitOfMeasureShortcut + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", transactionsCount=" + transactionsCount +
                ", summarizedValue=" + summarizedValue +
                ", averageOfReadings=" + averageOfReadings +
                ", sensorDataList=" + sensorDataList +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SensorDataBucket that = (SensorDataBucket) o;
        return Objects.equals(id, that.id) && Objects.equals(sensorName, that.sensorName) && Objects.equals(unitOfMeasureName, that.unitOfMeasureName) && Objects.equals(unitOfMeasureShortcut, that.unitOfMeasureShortcut) && Objects.equals(startDate, that.startDate) && Objects.equals(endDate, that.endDate) && Objects.equals(transactionsCount, that.transactionsCount) && Objects.equals(summarizedValue, that.summarizedValue) && Objects.equals(averageOfReadings, that.averageOfReadings) && Objects.equals(sensorDataList, that.sensorDataList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sensorName, unitOfMeasureName, unitOfMeasureShortcut, startDate, endDate, transactionsCount, summarizedValue, averageOfReadings, sensorDataList);
    }

}
