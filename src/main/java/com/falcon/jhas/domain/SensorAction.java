package com.falcon.jhas.domain;


import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Objects;

@Document("sensor_action")
public class SensorAction {

    @Id
    private String id;

    private String sensorName;

    private String action;

    // For support GET http://192.168.0.12:80/switch-one/on
    private String query;

    public static Builder builder() {
        return new Builder();
    }

    public static Builder copy(SensorAction original) {
        return new Builder()
                .id(original.getId())
                .sensorName(original.getSensorName())
                .action(original.getAction())
                .query(original.getQuery());
    }

    public String getId() {
        return id;
    }

    public String getSensorName() {
        return sensorName;
    }

    public String getAction() {
        return action;
    }

    public String getQuery() {
        return query;
    }

    protected SensorAction() {
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SensorAction that = (SensorAction) o;
        return Objects.equals(id, that.id) && Objects.equals(sensorName, that.sensorName) && Objects.equals(action, that.action) && Objects.equals(query, that.query);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sensorName, action, query);
    }

    @Override
    public String toString() {
        return super.toString();
    }

    private SensorAction(Builder builder) {
        this.id = builder.id;
        this.sensorName = builder.sensorName;
        this.action = builder.action;
        this.query = builder.query;
    }

    public static class Builder {
        private String id;
        private String sensorName;
        private String action;
        private String query;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder sensorName(String sensorName) {
            this.sensorName = sensorName;
            return this;
        }

        public Builder action(String action) {
            this.action = action;
            return this;
        }

        public Builder query(String query) {
            this.query = query;
            return this;
        }

        public SensorAction build() {
            return new SensorAction(this);
        }
    }

}
