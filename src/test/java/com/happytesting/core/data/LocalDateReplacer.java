package com.happytesting.core.data;

import java.time.LocalDate;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.happytesting.core.HappyTestingTestException;
import com.happytesting.core.utils.DateTimeUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;

@UtilityClass
public class LocalDateReplacer {

    public static LocalDate calculateDate(String value) {
        if ("today".equals(value)) {
            return DateTimeUtils.TODAY.get();
        }
        Pattern p = Pattern.compile("today([-+])(\\d+)(day|month|year)");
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
        return DateSign.getFunction(sign, datePart).apply(LocalDate.now(), Integer.parseInt(number));
    }

    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    private enum DateSign {
        MINUS_DAY(LocalDate::minusDays),
        PLUS_DAY(LocalDate::plusDays),
        PLUS_MONTH(LocalDate::plusMonths),
        MINUS_MONTH(LocalDate::minusMonths),
        PLUS_YEAR(LocalDate::plusYears),
        MINUS_YEAR(LocalDate::minusYears);

        final BiFunction<LocalDate, Integer, LocalDate> calculationFunction;

        public static BiFunction<LocalDate, Integer, LocalDate> getFunction(Character sign, String datePart) {
            return DateSign.valueOf((sign.equals('-') ? "MINUS_" : "PLUS_") + datePart.toUpperCase()).calculationFunction;
        }
    }
}
