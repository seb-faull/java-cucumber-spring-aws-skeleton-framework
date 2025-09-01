package com.happytesting.core.data.converter.common;

import java.time.LocalDateTime;

import com.happytesting.core.data.LocalDateTimeReplacer;
import com.happytesting.core.utils.DateTimeUtils;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class LocalDateTimeConverter implements Converter<String, LocalDateTime> {

    @Override
    public LocalDateTime convert(String source) {
        if (source.startsWith("now")) {
            return LocalDateTimeReplacer.calculateDateTime(source);
        }
        return LocalDateTime.parse(source, DateTimeUtils.DATE_TIME_FORMATTER);
    }
}
