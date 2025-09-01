package com.happytesting.core.data.converter.common;

import java.time.LocalTime;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.annotations.NotNull;

@Component
public class LocalTimeConverter implements Converter<String, LocalTime> {

    @Override
    public LocalTime convert(@NotNull String source) {
        if (source.equalsIgnoreCase("now"))
            return LocalTime.now();
        return LocalTime.parse(source);
    }
}
