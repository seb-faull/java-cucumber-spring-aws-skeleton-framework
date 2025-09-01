package com.happytesting.core.data.converter.common;

import java.time.YearMonth;

import com.happytesting.core.data.LocalDateReplacer;
import lombok.NonNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class YearMonthConverter implements Converter<String, YearMonth> {

    @Override
    public YearMonth convert(@NonNull String source) {
        if (source.startsWith("today"))
            return YearMonth.from(LocalDateReplacer.calculateDate(source));
        return YearMonth.parse(source);
    }
}
