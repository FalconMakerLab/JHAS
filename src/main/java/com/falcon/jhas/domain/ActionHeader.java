package com.falcon.jhas.domain;

import java.util.List;
import java.util.Objects;

public class ActionHeader {
    private final String name;
    private final List<String> values;

    public String getName() {
        return name;
    }

    public List<String> getValues() {
        return values;
    }

    public static ActionHeader create(String headerName, List<String> headerValues) {
        return new ActionHeader(headerName, headerValues);
    }

    private ActionHeader(String name, List<String> values) {
        this.name = name;
        this.values = values;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ActionHeader that = (ActionHeader) o;
        return Objects.equals(name, that.name) && Objects.equals(values, that.values);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, values);
    }

    @Override
    public String toString() {
        return "ActionHeader{" +
                "headerName='" + name + '\'' +
                ", headerValues=" + values +
                '}';
    }
}
