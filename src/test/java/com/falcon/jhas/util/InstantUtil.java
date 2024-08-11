package com.falcon.jhas.util;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public final class InstantUtil {
    public static Boolean isEqualToTheMinuteToNow(Instant value) {
        return value.truncatedTo(ChronoUnit.MINUTES).equals(Instant.now().truncatedTo(ChronoUnit.MINUTES));
    }

    /**
     * MongoDB provides only millisecond-precision which truncates the nano-adjustment of Instant
     * when reading the date back.
     */
    public static Boolean isEqualToTheMillis(Instant value, Instant otherValue) {
        return value.truncatedTo(ChronoUnit.MILLIS).equals(otherValue.truncatedTo(ChronoUnit.MILLIS));
    }
}
