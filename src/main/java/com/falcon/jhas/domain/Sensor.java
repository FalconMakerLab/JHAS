package com.falcon.jhas.domain;

import com.falcon.jhas.domain.enumeration.SensorType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Objects;

@Document("sensor")
public class Sensor {
    @Id
    private String name;

    private String description;

    private Instant creationDate;

    private Instant lastSeen;

    private String lastData;

    private String uomForLastData;

    private SensorType sensorType;

    protected Sensor() {
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Builder copy(Sensor sensor) {
        return new Builder(sensor);
    }

    public Builder copy() {
        return new Builder(this);
    }

    private Sensor(Builder builder) {
        name = builder.name;
        description = builder.description;
        creationDate = builder.creationDate;
        lastSeen = builder.lastSeen;
        lastData = builder.lastData;
        uomForLastData = builder.uomForLastData;
        sensorType = builder.sensorType;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreationDate() {
        return creationDate;
    }

    public Instant getLastSeen() {
        return lastSeen;
    }

    public String getLastData() {
        return lastData;
    }

    public SensorType getSensorType() {
        return sensorType;
    }

    public String getUomForLastData() {
        return uomForLastData;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sensor sensor = (Sensor) o;
        return Objects.equals(name, sensor.name) && Objects.equals(description, sensor.description) && Objects.equals(creationDate, sensor.creationDate) && Objects.equals(lastSeen, sensor.lastSeen) && Objects.equals(lastData, sensor.lastData) && Objects.equals(uomForLastData, sensor.uomForLastData) && sensorType == sensor.sensorType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, creationDate, lastSeen, lastData, uomForLastData, sensorType);
    }

    @Override
    public String toString() {
        return "Sensor{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", creationDate=" + creationDate +
                ", lastSeen=" + lastSeen +
                ", lastData='" + lastData + '\'' +
                ", uomForLastData='" + uomForLastData + '\'' +
                ", sensorType=" + sensorType +
                '}';
    }


    public static final class Builder {
        private String name;
        private String description;
        private Instant creationDate;
        private Instant lastSeen;
        private String lastData;
        private String uomForLastData;
        private SensorType sensorType;

        public Builder() {
        }

        public Builder(Sensor copy) {
            this.name = copy.getName();
            this.description = copy.getDescription();
            this.creationDate = copy.getCreationDate();
            this.lastSeen = copy.getLastSeen();
            this.lastData = copy.getLastData();
            this.uomForLastData = copy.getUomForLastData();
            this.sensorType = copy.getSensorType();
        }

        public Builder name(String val) {
            name = val;
            return this;
        }

        public Builder description(String val) {
            description = val;
            return this;
        }

        public Builder creationDate(Instant val) {
            creationDate = val;
            return this;
        }

        public Builder lastSeen(Instant val) {
            lastSeen = val;
            return this;
        }

        public Builder lastData(String val) {
            lastData = val;
            return this;
        }

        public Builder uomForLastData(String val) {
            uomForLastData = val;
            return this;
        }

        public Builder sensorType(SensorType val) {
            sensorType = val;
            return this;
        }

        public Sensor build() {
            return new Sensor(this);
        }
    }
}
