package com.happytesting.core.data.converter.common;

import java.time.Month;

import com.happytesting.core.data.LocalDateReplacer;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class MonthConverter implements Converter<String, Month> {

    @Override
    public Month convert(String source) {
        if (source.startsWith("today"))
            return Month.from(LocalDateReplacer.calculateDate(source));
        return Month.valueOf(source);
    }
}
