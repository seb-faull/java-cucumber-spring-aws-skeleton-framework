package com.happytesting.spring.util.qualifiers;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.Getter;
import lombok.experimental.UtilityClass;

@UtilityClass
public class JacksonObjectMappers {

    public static final String UPPER_CAMEL_CASE = "UpperCamelCase";
    public static final String LOWER_CAMEL_CASE = "LowerCamelCase";

    public static final ObjectMapper DEFAULT_OBJECT_MAPPER = new ObjectMapper()
            .setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
            .findAndRegisterModules();

    @Getter(onMethod_ = {@JsonIgnore, @JsonAnyGetter})
    public abstract class MalformedFieldsAware {

        /**
         * Map of malformed fields, where the key is the field name and the value is the malformed value simulation.
         * Used to provide additional fields to trigger validation errors (e.g. to serialize a non-existing enum value).
         */
        private final Map<String, String> malformedFields = new HashMap<>();
    }
}
