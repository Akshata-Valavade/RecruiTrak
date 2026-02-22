
package com.arrow.gc.recruitrak.util;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class DateTimeUtils {
    public static LocalDateTime getCurrentUtcDateTime() {
        return LocalDateTime.now(ZoneId.of("UTC"));
    }

    public static LocalDateTime convertToUtc(LocalDateTime localDateTime) {
        ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.systemDefault());
        return zonedDateTime.withZoneSameInstant(ZoneId.of("UTC")).toLocalDateTime();
    }

    public static LocalDateTime convertToLocalTime(LocalDateTime utcDateTime) {
        ZonedDateTime zonedDateTime = utcDateTime.atZone(ZoneId.of("UTC"));
        return zonedDateTime.withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
    }
}
