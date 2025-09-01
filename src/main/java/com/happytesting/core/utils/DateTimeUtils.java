package com.happytesting.core.utils;

import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SUNDAY;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import java.util.function.Supplier;

import lombok.NonNull;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DateTimeUtils {

    public static final Supplier<LocalDateTime> NOW = LocalDateTime::now;
    public static final Supplier<LocalDate> TODAY = LocalDate::now;
    public static final Supplier<Instant> NOW_INSTANT = () -> new Date().toInstant();
    public static final String DATE_TIME_FORMAT_PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";

    public static final DateTimeFormatter INSTANT_TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

    public static final DateTimeFormatter YEAR_MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_PATTERN)
            .withZone(ZoneId.systemDefault());

    public static LocalDateTime instantToLocalDateTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }

    public static LocalDateTime startOfDay(@NonNull LocalDateTime ldt) {
        return ldt.with(LocalTime.MIN);
    }

    public static LocalDateTime endOfDay(@NonNull LocalDateTime ldt) {
        return ldt.with(LocalTime.MAX);
    }

    public static LocalDateTime startOfWeek(@NonNull LocalDateTime ldt) {
        return startOfDay(ldt.with(TemporalAdjusters.previousOrSame(MONDAY)));
    }

    public static LocalDateTime endOfWeek(@NonNull LocalDateTime ldt) {
        return endOfDay(ldt.with(TemporalAdjusters.nextOrSame(SUNDAY)));
    }

    public static LocalDateTime startOfMonth(@NonNull LocalDateTime ldt) {
        return startOfDay(ldt.with(TemporalAdjusters.firstDayOfMonth()));
    }

    public static LocalDateTime endOfMonth(@NonNull LocalDateTime ldt) {
        return endOfDay(ldt.with(TemporalAdjusters.lastDayOfMonth()));
    }

    public static LocalDateTime startOfYear(@NonNull LocalDateTime ldt) {
        return startOfDay(ldt.with(TemporalAdjusters.firstDayOfYear()));
    }

    public static LocalDateTime endOfYear(@NonNull LocalDateTime ldt) {
        return endOfDay(ldt.with(TemporalAdjusters.lastDayOfYear()));
    }

    public static int getWeeksNumberBetween(@NonNull LocalDateTime start, @NonNull LocalDateTime end) {
        var startDate = start.with(TemporalAdjusters.previousOrSame(MONDAY));
        var endDate = end.with(TemporalAdjusters.nextOrSame(SUNDAY));
        return (int) ChronoUnit.WEEKS.between(startDate, endDate.plusDays(1));
    }

    public static int getWeeksNumberOfMonth(@NonNull LocalDateTime ldt) {
        return getWeeksNumberBetween(ldt.withDayOfMonth(1), ldt.with(TemporalAdjusters.lastDayOfMonth()));
    }
}
