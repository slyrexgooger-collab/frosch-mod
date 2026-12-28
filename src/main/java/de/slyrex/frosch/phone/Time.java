package de.slyrex.frosch.phone;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Times in the short way a phone writes them. */
final class Time {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH), WEEKDAY = DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH),
            DAY = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH), LONG = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH);

    private Time() {
    }

    private static LocalDateTime at(long millis) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());
    }

    static String clock() {
        return LocalDateTime.now().format(CLOCK);
    }

    static String clock(long millis) {
        return at(millis).format(CLOCK);
    }

    static String date() {
        return LocalDate.now().format(LONG);
    }

    /** For lists: the clock today, then "Yesterday", the day of the week, or the date. */
    static String list(long millis) {
        LocalDateTime t = at(millis);
        long days = LocalDate.now().toEpochDay() - t.toLocalDate().toEpochDay();
        return days <= 0 ? t.format(CLOCK) : days == 1 ? "Yesterday" : days < 7 ? t.format(WEEKDAY) : t.format(DAY);
    }

    /** For the line above a group of messages. */
    static String full(long millis) {
        LocalDateTime t = at(millis);
        long days = LocalDate.now().toEpochDay() - t.toLocalDate().toEpochDay();
        return (days <= 0 ? "Today" : days == 1 ? "Yesterday" : days < 7 ? t.format(WEEKDAY) : t.format(DAY)) + " " + t.format(CLOCK);
    }

    static String ago(long millis) {
        long min = (System.currentTimeMillis() - millis) / 60_000;
        return min < 1 ? "just now" : min < 60 ? min + " min ago" : min < 1440 ? min / 60 + " h ago" : min < 2880 ? "yesterday" : min / 1440 + " days ago";
    }

    /** 75 becomes 1:15. */
    static String length(long seconds) {
        long h = seconds / 3600, m = seconds / 60 % 60, s = seconds % 60;
        return h > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s) : String.format(Locale.ROOT, "%d:%02d", m, s);
    }
}
