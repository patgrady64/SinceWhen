package com.patgrady64.sincewhen;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class MomentDatesTest {
    private static long start(String isoDate, ZoneId zone) {
        return LocalDate.parse(isoDate).atStartOfDay(zone).toInstant().toEpochMilli();
    }

    @Test public void tomorrowIsFutureUntilLocalMidnight() {
        for (String id : new String[]{"Asia/Tokyo", "Asia/Kolkata", "Pacific/Kiritimati",
                "Europe/Paris", "UTC", "America/New_York", "Pacific/Honolulu"}) {
            ZoneId zone = ZoneId.of(id);
            long event = start("2027-01-01", zone);
            assertEquals(1L, MomentDates.daysUntil(event - 1, event, zone));
            assertEquals(0L, MomentDates.daysUntil(event, event, zone));
            assertEquals(0L, MomentDates.daysUntil(event + 1000, event, zone));
            assertEquals(-1L, MomentDates.daysUntil(start("2027-01-02", zone), event, zone));
        }
    }

    @Test public void pickerKeepsTheLocalDateIncludingLateEvening() {
        long picker = Instant.parse("2026-12-30T00:00:00Z").toEpochMilli();
        for (String id : new String[]{"Asia/Tokyo", "America/New_York", "Pacific/Auckland"}) {
            ZoneId zone = ZoneId.of(id);
            long event = start("2026-12-30", zone);
            assertEquals(picker, MomentDates.toPicker(event, zone));
            assertEquals(picker, MomentDates.toPicker(event + 23 * 3600000L, zone));
            assertEquals(event, MomentDates.fromPicker(picker, zone));
        }
    }

    @Test public void aShortOrLongDayStillCountsAsOne() {
        ZoneId zone = ZoneId.of("America/New_York");
        for (String iso : new String[]{"2026-03-08", "2026-11-01"}) {
            long from = start(iso, zone);
            long to = start(LocalDate.parse(iso).plusDays(1).toString(), zone);
            assertEquals(1L, MomentDates.daysUntil(from, to, zone));
            assertEquals(-1L, MomentDates.daysUntil(to, from, zone));
            assertEquals(Period.ofDays(1), MomentDates.elapsed(from, to, zone));
        }
    }

    @Test public void calendarAnniversaryIncludesLeapDay() {
        ZoneId zone = ZoneId.of("Europe/London");
        long a = start("2023-03-01", zone), b = start("2024-03-01", zone);
        assertEquals(366L, MomentDates.daysUntil(a, b, zone));
        assertEquals(Period.ofYears(1), MomentDates.elapsed(a, b, zone));
    }
}
