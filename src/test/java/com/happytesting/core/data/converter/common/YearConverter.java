package com.happytesting.core.data.converter.common;

import java.time.Year;

import com.happytesting.core.data.LocalDateReplacer;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class YearConverter implements Converter<String, Year> {

    @Override
    public Year convert(String source) {
        if (source.startsWith("today"))
            return Year.from(LocalDateReplacer.calculateDate(source));
        return Year.parse(source);
    }
}
