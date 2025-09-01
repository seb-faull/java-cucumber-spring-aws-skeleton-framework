package com.happytesting.core.data.converter.common;

import java.time.LocalDate;

import com.happytesting.core.data.LocalDateReplacer;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class LocalDateConverter implements Converter<String, LocalDate> {

    @Override
    public LocalDate convert(String source) {
        if (source.startsWith("today"))
            return LocalDateReplacer.calculateDate(source);
        return LocalDate.parse(source);
    }
}
