package com.falcon.jhas.domain;

import java.util.List;
import java.util.Objects;

public class ActionHeader {
    private final String headerName;
    private final List<String> headerValues;

    public String getHeaderName() {
        return headerName;
    }

    public List<String> getHeaderValues() {
        return headerValues;
    }

    public static ActionHeader create(String headerName, List<String> headerValues) {
        return new ActionHeader(headerName, headerValues);
    }

    private ActionHeader(String headerName, List<String> headerValues) {
        this.headerName = headerName;
        this.headerValues = headerValues;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ActionHeader that = (ActionHeader) o;
        return Objects.equals(headerName, that.headerName) && Objects.equals(headerValues, that.headerValues);
    }

    @Override
    public int hashCode() {
        return Objects.hash(headerName, headerValues);
    }

    @Override
    public String toString() {
        return "ActionHeader{" +
                "headerName='" + headerName + '\'' +
                ", headerValues=" + headerValues +
                '}';
    }
}
