package utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** One place for date formats, so all screens look the same. */
public final class Formats {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Formats() {
    }

    public static String dateTime(LocalDateTime value) {
        return value == null ? "-" : DATE_TIME.format(value);
    }
}
