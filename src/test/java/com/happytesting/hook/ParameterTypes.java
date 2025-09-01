package com.happytesting.hook;

import java.lang.reflect.Type;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.happytesting.core.context.ParamReplacer;
import com.happytesting.rest.client.model.ErrorDetails;
import io.cucumber.java.*;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.convert.ConversionService;

import static com.happytesting.spring.util.qualifiers.JacksonObjectMappers.LOWER_CAMEL_CASE;

public class ParameterTypes extends AbstractHook {

    private final ObjectMapper objectMapper;
    private final ParamReplacer paramReplacer;
    private final ConversionService conversionService;

    @Autowired
    public ParameterTypes(@Qualifier(LOWER_CAMEL_CASE) ObjectMapper objectMapper, ParamReplacer paramReplacer, ConversionService conversionService) {
        this.objectMapper = objectMapper;
        this.paramReplacer = paramReplacer;
        this.conversionService = conversionService;
    }

    @DefaultDataTableEntryTransformer(replaceWithEmptyString = "[empty]")
    public Object defaultTransformer(Map<String, String> fromValue, Type toValueType) {
        fromValue.replaceAll((k, v) -> paramReplacer.replaceData(v));
        JavaType javaType = objectMapper.constructType(toValueType);
        return objectMapper.convertValue(fromValue, javaType);
    }

    @DefaultParameterTransformer
    @DefaultDataTableCellTransformer(replaceWithEmptyString = "[empty]")
    public Object defaultTransformer(String fromValue, Type toValueType) {
        var value = paramReplacer.replaceData(fromValue);
        JavaType javaType = objectMapper.constructType(toValueType);
        if (conversionService.canConvert(String.class, javaType.getRawClass()))
            return conversionService.convert(value, javaType.getRawClass());
        return objectMapper.convertValue(value, javaType);
    }

    @SneakyThrows(JsonProcessingException.class)
    @DocStringType(contentType = "json")
    public JsonNode json(String docString) {
        return objectMapper.readTree(paramReplacer.replaceData(docString));
    }

    @DataTableType
    public ErrorDetails errorDetails(final Map<String, String> row) {
        row.keySet().forEach((key -> row.compute(key,
                (k, v) -> {
                    String processedValue = paramReplacer.replaceData(v);
                    processedValue = processedValue.replaceAll("\\[\\d+\\]", "[]");
                    return processedValue;
                }

        )));
        JavaType javaType = objectMapper.constructType(ErrorDetails.class);
        ErrorDetails errorDetails = objectMapper.convertValue(row, javaType);
        return errorDetails;
    }

    @ParameterType("starts|equals|contains")
    public String matching(String matching) {
        return paramReplacer.replaceData(matching);
    }

    @ParameterType("asc|desc")
    public String orderType(String order) {
        return paramReplacer.replaceData(order);
    }
}
