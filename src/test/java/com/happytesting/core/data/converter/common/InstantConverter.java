package com.happytesting.core.data.converter.common;

import java.time.Instant;
import java.time.ZoneId;

import com.happytesting.core.data.LocalDateTimeReplacer;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class InstantConverter implements Converter<String, Instant> {

    @Override
    public Instant convert(String source) {
        if (source.startsWith("now")) {
            return Instant.from(LocalDateTimeReplacer.calculateDateTime(source)
                    .atZone(ZoneId.systemDefault()));
        }
        return Instant.parse(source);
    }
}
