package com.falcon.jhas.domain;


import com.falcon.jhas.domain.enumeration.RequestType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;
import java.util.Objects;

@Document("sensor_action")
public class SensorAction {

    @Id
    private String id;

    private String sensorName;

    private String action;

    // For support GET http://192.168.0.12:80/switch-one/on
    /**
     * Full url to execute by {@link org.springframework.web.reactive.function.client.WebClient}
     * http://192.168.0.12:80/switch-one/on
     */
    private String query;

    private List<ActionHeader> headers;

    private RequestType requestType;

    public static Builder builder() {
        return new Builder();
    }

    public static Builder copy(SensorAction original) {
        return new Builder()
                .id(original.getId())
                .sensorName(original.getSensorName())
                .action(original.getAction())
                .query(original.getQuery())
                .headers(original.getHeaders())
                .requestType(original.getRequestType());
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

    public RequestType getRequestType() {
        return requestType;
    }

    public List<ActionHeader> getHeaders() {
        return headers;
    }

    protected SensorAction() {
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SensorAction that = (SensorAction) o;
        return Objects.equals(id, that.id) && Objects.equals(sensorName, that.sensorName) && Objects.equals(action, that.action) && Objects.equals(query, that.query) && Objects.equals(headers, that.headers) && requestType == that.requestType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sensorName, action, query, headers, requestType);
    }

    @Override
    public String toString() {
        return "SensorAction{" +
                "id='" + id + '\'' +
                ", sensorName='" + sensorName + '\'' +
                ", action='" + action + '\'' +
                ", query='" + query + '\'' +
                ", headers=" + headers +
                ", requestType=" + requestType +
                '}';
    }

    private SensorAction(Builder builder) {
        this.id = builder.id;
        this.sensorName = builder.sensorName;
        this.action = builder.action;
        this.query = builder.query;
        this.requestType = builder.requestType;
        this.headers = builder.headers;
    }

    public static class Builder {
        private String id;
        private String sensorName;
        private String action;
        private String query;
        private List<ActionHeader> headers;
        private RequestType requestType;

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

        public Builder headers(List<ActionHeader> headers) {
            this.headers = headers;
            return this;
        }

        public Builder requestType(RequestType requestType) {
            this.requestType =  requestType;
            return this;
        }

        public SensorAction build() {
            return new SensorAction(this);
        }
    }

}
