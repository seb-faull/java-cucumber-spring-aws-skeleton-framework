package com.happytesting.spring;

import java.util.List;
import java.util.Locale;
import java.util.Random;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.happytesting.spring.util.qualifiers.JacksonObjectMappers;
import static com.happytesting.spring.util.qualifiers.JacksonObjectMappers.LOWER_CAMEL_CASE;
import static com.happytesting.spring.util.qualifiers.JacksonObjectMappers.UPPER_CAMEL_CASE;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Primary;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.test.context.ContextConfiguration;

@Slf4j
@ContextConfiguration
@ComponentScan("com.happytesting")
public class SpringConfig {

    @Primary
    @Bean(UPPER_CAMEL_CASE)
    public ObjectMapper objectMapper() {
        return JacksonObjectMappers.DEFAULT_OBJECT_MAPPER.copy()
                .setPropertyNamingStrategy(PropertyNamingStrategies.UPPER_CAMEL_CASE);
    }

    @Bean(LOWER_CAMEL_CASE)
    public ObjectMapper restApiObjectMapper() {
        return JacksonObjectMappers.DEFAULT_OBJECT_MAPPER.copy()
                .setPropertyNamingStrategy(PropertyNamingStrategies.LOWER_CAMEL_CASE);
    }

    @Bean
    public ConversionService genericConversionService(List<Converter<?, ?>> converters) {
        DefaultConversionService defaultConversionService = new DefaultConversionService();
        for (Converter<?, ?> converter : converters) {
            defaultConversionService.addConverter(converter);
        }
        return defaultConversionService;
    }

    @Bean
    public Faker faker(@Value("${happytesting.data.generation.seed:${random.int}}") int seed) {
        log.info("Faker seed: {}", seed);
        return new Faker(Locale.ENGLISH, new Random(seed));
    }
}
