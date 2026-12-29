package com.patgrady64.sincewhen;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

/** Moments store instants in milliseconds. Day labels follow the device calendar. */
public final class MomentDates {
    private MomentDates() {}

    private static LocalDate date(long millis, ZoneId zone) {
        return Instant.ofEpochMilli(millis).atZone(zone).toLocalDate();
    }

    public static long daysUntil(long now, long event, ZoneId zone) {
        return ChronoUnit.DAYS.between(date(now, zone), date(event, zone));
    }

    public static Period elapsed(long event, long now, ZoneId zone) {
        return Period.between(date(event, zone), date(now, zone));
    }

    // MaterialDatePicker represents a calendar day as midnight UTC in both directions.
    public static long toPicker(long event, ZoneId zone) {
        return date(event, zone).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
    }

    public static long fromPicker(long selected, ZoneId zone) {
        return date(selected, ZoneOffset.UTC).atStartOfDay(zone).toInstant().toEpochMilli();
    }
}
