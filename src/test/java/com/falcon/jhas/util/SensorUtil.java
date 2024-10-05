package com.falcon.jhas.util;

import com.falcon.jhas.domain.Sensor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

public abstract class SensorUtil {
    public static List<Sensor> createMultiple(int sensorsCount) {
        List<Sensor> sensors = new ArrayList<>();
        IntStream.range(0, sensorsCount).forEach(x -> sensors.add(Sensor.create(String.valueOf(ThreadLocalRandom.current().nextInt()))));
        return sensors;
    }
}
