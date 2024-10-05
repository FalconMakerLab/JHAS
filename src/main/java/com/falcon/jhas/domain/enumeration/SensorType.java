package com.falcon.jhas.domain.enumeration;

public enum SensorType {

    READ("READ"),
    ACTION("ACTION");

    final String value;
    SensorType(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return this.value;
    }
}
