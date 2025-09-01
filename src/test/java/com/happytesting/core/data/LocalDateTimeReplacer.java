package com.happytesting.core.data;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.happytesting.core.HappyTestingTestException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;

@UtilityClass
public class LocalDateTimeReplacer {

    public static LocalDateTime calculateDateTime(String value) {
        var now = LocalDateTime.now();
        if ("now".equals(value)) {
            return now;
        }

        Pattern p = Pattern.compile("now([-+])(\\d+)(year|month|day|hour|minute)");
        Matcher m = p.matcher(value);
        Character sign = null;
        String number = null;
        String datePart = null;
        while (m.find()) {
            sign = m.group(1).charAt(0);
            number = m.group(2);
            datePart = m.group(3);
        }

        if (Stream.of(sign, number, datePart).anyMatch(Objects::isNull)) {
            throw new HappyTestingTestException("Unable to calculate date of - " + value);
        }

        return DateTimeSign.getFunction(sign, datePart).apply(now, Integer.parseInt(number));
    }

    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    private enum DateTimeSign {

        MINUS_YEAR(LocalDateTime::minusYears),
        PLUS_YEAR(LocalDateTime::plusYears),
        MINUS_MONTH(LocalDateTime::minusMonths),
        PLUS_MONTH(LocalDateTime::plusMonths),
        MINUS_DAY(LocalDateTime::minusDays),
        PLUS_DAY(LocalDateTime::plusDays),
        MINUS_HOUR(LocalDateTime::minusHours),
        PLUS_HOUR(LocalDateTime::plusHours),
        MINUS_MINUTE(LocalDateTime::minusMinutes),
        PLUS_MINUTE(LocalDateTime::plusMinutes);

        final BiFunction<LocalDateTime, Integer, LocalDateTime> calculationFunction;

        public static BiFunction<LocalDateTime, Integer, LocalDateTime> getFunction(Character sign, String datePart) {
            return DateTimeSign.valueOf((sign.equals('-') ? "MINUS_" : "PLUS_") + datePart.toUpperCase()).calculationFunction;
        }
    }
}
